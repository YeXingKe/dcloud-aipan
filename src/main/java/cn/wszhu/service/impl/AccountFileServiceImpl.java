package cn.wszhu.service.impl;

import cn.wszhu.controller.req.FolderCreateReq;
import cn.wszhu.mapper.AccountFileMapper;
import cn.wszhu.mapper.FileMapper;
import cn.wszhu.service.AccountFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AccountFileServiceImpl implements AccountFileService {

    @Autowired
    private AccountFileMapper accountFileMapper;

    @Autowired
    private FileMapper fileMapper;

    @Override
    public void createFolder(FolderCreateReq createRootFolderReq) {

    }
}