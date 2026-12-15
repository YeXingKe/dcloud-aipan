package cn.wszhu.service.impl;

import cn.wszhu.component.StoreEngine;
import cn.wszhu.config.AccountConfig;
import cn.wszhu.config.SiloConfig;
import cn.wszhu.controller.req.AccountRegisterReq;
import cn.wszhu.enums.AccountRoleEnum;
import cn.wszhu.enums.BizCodeEnum;
import cn.wszhu.exception.BizException;
import cn.wszhu.mapper.AccountMapper;
import cn.wszhu.model.AccountDO;
import cn.wszhu.service.AccountService;
import cn.wszhu.util.CommonUtil;
import cn.wszhu.util.SpringBeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@Slf4j
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private StoreEngine fileStoreEngine;

    @Autowired
    private SiloConfig siloConfig;

    /**
     * 1、查询手机号是否重复
     * 2、加密密码
     * 3、插入数据库
     * 4、其他相关初始化操作
     * @param req
     */
    @Override
    public void register(AccountRegisterReq req) {

        //1、查询手机号是否重复
        List<AccountDO> accountDOList = accountMapper.selectList(new QueryWrapper<AccountDO>().eq("phone", req.getPhone()));
        if(!accountDOList.isEmpty()){
            throw new BizException(BizCodeEnum.ACCOUNT_REPEAT);
        }

        AccountDO accountDO = SpringBeanUtil.copyProperties(req, AccountDO.class);

        //加密密码
        String digestAsHex = DigestUtils.md5DigestAsHex((AccountConfig.ACCOUNT_SALT + req.getPassword()).getBytes());
//        accountDO.setPassword(digestAsHex);
        accountDO.setRole(AccountRoleEnum.COMMON.name());
        accountMapper.insert(accountDO);

        //其他操作 TODO


    }

    @Override
    public String uploadAvatar(MultipartFile file) {
        String filename = CommonUtil.getFilePath(file.getOriginalFilename());
        fileStoreEngine.upload(siloConfig.getAvatarBucketName(), filename, file);
        return siloConfig.getEndpoint()+"/"+siloConfig.getAvatarBucketName()+"/"+filename;
    }
}
