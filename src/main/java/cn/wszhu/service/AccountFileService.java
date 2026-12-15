package cn.wszhu.service;

import cn.wszhu.controller.req.FolderCreateReq;

public interface AccountFileService {
    /**
     * 创建文件夹
     * @param createRootFolderReq
     */
    void createFolder(FolderCreateReq createRootFolderReq);
}
