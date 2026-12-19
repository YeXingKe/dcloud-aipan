package cn.wszhu.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.wszhu.config.AccountConfig;
import cn.wszhu.controller.req.ShareCancelReq;
import cn.wszhu.controller.req.ShareCreateReq;
import cn.wszhu.dto.AccountDTO;
import cn.wszhu.dto.ShareDTO;
import cn.wszhu.enums.BizCodeEnum;
import cn.wszhu.enums.ShareDayTypeEnum;
import cn.wszhu.enums.ShareStatusEnum;
import cn.wszhu.enums.ShareTypeEnum;
import cn.wszhu.exception.BizException;
import cn.wszhu.interceptor.LoginInterceptor;
import cn.wszhu.mapper.ShareFileMapper;
import cn.wszhu.mapper.ShareMapper;
import cn.wszhu.model.ShareDO;
import cn.wszhu.model.ShareFileDO;
import cn.wszhu.service.AccountFileService;
import cn.wszhu.service.ShareService;
import cn.wszhu.util.SpringBeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class ShareServiceImpl implements ShareService {
    @Autowired
    private ShareMapper shareMapper;

    @Autowired
    private ShareFileMapper shareFileMapper;

    @Autowired
    private AccountFileService fileService;

    @Override
    public List<ShareDTO> listShare() {
        AccountDTO accountDTO = LoginInterceptor.threadLocal.get();

        List<ShareDO> shareDOList = shareMapper.selectList(new QueryWrapper<ShareDO>()
                .eq("account_id", accountDTO.getId()).orderByDesc("gmt_create"));

        return SpringBeanUtil.copyProperties(shareDOList, ShareDTO.class);
    }

    /**
     * * 检查分享文件的权限
     * * 生成分享链接和持久化数据库
     * * 生成分享详情和持久化数据库
     * @param req
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShareDTO createShare(ShareCreateReq req) {

        //1、检查分享文件的权限
        List<Long> fileIds = req.getFileIds();
        fileService.checkFileIdLegal(fileIds, req.getAccountId());

        //2、生成分享链接和持久化数据库
        Integer dayType = req.getShareDayType();
        Integer shareDays = ShareDayTypeEnum.getDaysByType(dayType);
        Long shareId = IdUtil.getSnowflakeNextId();
        //生成分享链接
        String shareUrl = AccountConfig.PAN_FRONT_DOMAIN_SHARE_API + shareId;
        log.info("shareUrl:{}",shareUrl);

        ShareDO shareDO = ShareDO.builder()
                .id(shareId)
                .shareName(req.getShareName())
                .shareType(ShareTypeEnum.valueOf(req.getShareType()).name())
                .shareDayType(dayType)
                .shareDay(shareDays)
                .shareUrl(shareUrl)
                .shareStatus(ShareStatusEnum.USED.name())
                .accountId(req.getAccountId()).build();

        if(ShareDayTypeEnum.PERMANENT.getDayType().equals(dayType)){
            shareDO.setShareEndTime(Date.from(LocalDate.of(9999,12,31)
                    .atStartOfDay(ZoneId.systemDefault()).toInstant()));
        }else {
            shareDO.setShareEndTime(new Date(System.currentTimeMillis() + shareDays * 24 * 3600 * 1000L));
        }
        if(ShareTypeEnum.NEED_CODE.name().equalsIgnoreCase(req.getShareType())){
            //生成提取码 6位
            String shareCode = RandomStringUtils.randomAlphabetic(6).toUpperCase();
            shareDO.setShareCode(shareCode);
        }
        shareMapper.insert(shareDO);

        //3、生成分享详情和持久化数据库
        List<ShareFileDO> shareFileDOS = new ArrayList<>();
        fileIds.forEach(fileId -> {
            ShareFileDO shareFileDO = ShareFileDO.builder()
                    .shareId(shareId)
                    .accountFileId(fileId)
                    .accountId(req.getAccountId())
                    .build();
            shareFileDOS.add(shareFileDO);
        });
        shareFileMapper.insertBatch(shareFileDOS);
        return SpringBeanUtil.copyProperties(shareDO, ShareDTO.class);
    }

    @Override
    public void cancelShare(ShareCancelReq req) {

        List<ShareDO> shareDOList = shareMapper.selectList(new QueryWrapper<ShareDO>()
                .eq("account_id", req.getAccountId()).in("id", req.getShareIds()));

        if(shareDOList.size() != req.getShareIds().size()){
            log.error("cancelShare,shareIds:{}",req.getShareIds());
            throw new BizException(BizCodeEnum.SHARE_CANCEL_ILLEGAL);
        }
        // 删除分享链接
        shareMapper.deleteBatchIds(req.getShareIds());

        //删除分享详情
        shareFileMapper.delete(new QueryWrapper<ShareFileDO>().in("share_id", req.getShareIds()));

    }
}
