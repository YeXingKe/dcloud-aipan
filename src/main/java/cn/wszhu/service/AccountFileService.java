package cn.wszhu.service;

import cn.wszhu.controller.req.FileUpdateReq;
import cn.wszhu.controller.req.FolderCreateReq;
import cn.wszhu.dto.AccountFileDTO;

import java.util.List;

public interface AccountFileService {
    /**
     * 获取文件列表
     * @param accountId
     * @param parentId
     * @return
     */
    List<AccountFileDTO> listFile(Long accountId, Long parentId);

    /**
     * 创建文件夹
     * @param req
     */
    Long createFolder(FolderCreateReq req);

    /**
     * 重命名文件
     * @param req
     */
    void renameFile(FileUpdateReq req);
}
