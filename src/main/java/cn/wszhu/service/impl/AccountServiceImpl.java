package cn.wszhu.service.impl;

import cn.wszhu.component.StoreEngine;
import cn.wszhu.config.AccountConfig;
import cn.wszhu.config.SiloConfig;
import cn.wszhu.controller.req.AccountLoginReq;
import cn.wszhu.controller.req.AccountRegisterReq;
import cn.wszhu.controller.req.FolderCreateReq;
import cn.wszhu.dto.AccountDTO;
import cn.wszhu.dto.StorageDTO;
import cn.wszhu.enums.AccountRoleEnum;
import cn.wszhu.enums.BizCodeEnum;
import cn.wszhu.exception.BizException;
import cn.wszhu.mapper.AccountFileMapper;
import cn.wszhu.mapper.AccountMapper;
import cn.wszhu.mapper.StorageMapper;
import cn.wszhu.model.AccountDO;
import cn.wszhu.model.AccountFileDO;
import cn.wszhu.model.StorageDO;
import cn.wszhu.service.AccountFileService;
import cn.wszhu.service.AccountService;
import cn.wszhu.util.CommonUtil;
import cn.wszhu.util.SpringBeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    @Autowired
    private AccountFileService accountFileService;

    @Autowired
    private StorageMapper storageMapper;

    @Autowired
    private AccountFileMapper accountFileMapper;

    /**
     * 1、查询手机号是否重复
     * 2、加密密码
     * 3、插入数据库
     * 4、其他相关初始化操作
     * @param req
     */
    @Transactional(rollbackFor = Exception.class)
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

        //创建默认的存储空间
        StorageDO storageDO = new StorageDO();
        storageDO.setAccountId(accountDO.getId());
        storageDO.setUsedSize(0L);
        storageDO.setTotalSize(AccountConfig.DEFAULT_STORAGE_SIZE);
        storageMapper.insert(storageDO);

        //初始化根目录
        FolderCreateReq createRootFolderReq = FolderCreateReq.builder()
                .accountId(accountDO.getId())
                .parentId(AccountConfig.ROOT_PARENT_ID)
                .folderName(AccountConfig.ROOT_FOLDER_NAME)
                .build();

        accountFileService.createFolder(createRootFolderReq);
    }

    @Override
    public String uploadAvatar(MultipartFile file) {
        String filename = CommonUtil.getFilePath(file.getOriginalFilename());
        fileStoreEngine.upload(siloConfig.getAvatarBucketName(), filename, file);
        return siloConfig.getEndpoint()+"/"+siloConfig.getAvatarBucketName()+"/"+filename;
    }

    @Override
    public AccountDTO login(AccountLoginReq req) {

        //处理密码
        String digestAsHex = DigestUtils.md5DigestAsHex((AccountConfig.ACCOUNT_SALT + req.getPassword()).getBytes());
        AccountDO accountDO = accountMapper.selectOne(new QueryWrapper<AccountDO>().eq("phone", req.getPhone()).eq("password", digestAsHex));
        if(accountDO == null){
            throw new BizException(BizCodeEnum.ACCOUNT_PWD_ERROR);
        }
        return SpringBeanUtil.copyProperties(accountDO,AccountDTO.class);
    }

    @Override
    public AccountDTO queryDetail(Long id) {

        //账号详情
        AccountDO accountDO = accountMapper.selectById(id);
        AccountDTO accountDTO = SpringBeanUtil.copyProperties(accountDO, AccountDTO.class);

        //获取存储信息
        StorageDO storageDO = storageMapper.selectOne(new QueryWrapper<StorageDO>().eq("account_id", id));
        accountDTO.setStorageDTO(SpringBeanUtil.copyProperties(storageDO, StorageDTO.class));

        //获取文件信息
        AccountFileDO accountFileDO = accountFileMapper.selectOne(new QueryWrapper<AccountFileDO>()
                .eq("account_id", id).eq("parent_id", AccountConfig.ROOT_PARENT_ID));
        accountDTO.setRootFileId(accountFileDO.getId());
        accountDTO.setRootFileName(accountFileDO.getFileName());

        return accountDTO;
    }
}
