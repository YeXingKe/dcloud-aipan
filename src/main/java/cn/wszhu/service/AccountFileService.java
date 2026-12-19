package cn.wszhu.service;

import cn.wszhu.controller.req.*;
import cn.wszhu.dto.AccountFileDTO;
import cn.wszhu.dto.FolderTreeNodeDTO;
import cn.wszhu.model.AccountFileDO;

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

    /**
     * 文件树接口
     *
     * @param accountId
     * @return
     */
    List<FolderTreeNodeDTO> folderTree(Long accountId);

    /**
     * 文件树接口
     *
     * @param accountId
     * @return
     */
    List<FolderTreeNodeDTO> folderTreeV2(Long accountId);

    /**
     * 普通小文件上传
     * @param req
     */
    void fileUpload(FileUploadReq req);

    /**
     * 批量移动目标文件夹
     * @param req
     */
    void moveBatch(FileBatchReq req);


    /**
     * 文件的批量删除
     * @param req
     */
    void delBatch(FileDelReq req);


    /**
     * 文件复制
     * @param req
     */
    void copyBatch(FileBatchReq req);

    /**
     * 文件秒传
     * @param req
     * @return
     */
    Boolean secondUpload(FileSecondUploadReq req);

    /**
     * 保存文件和文件关联关系
     * @param req
     * @param storeFileObjectKey
     */
    void saveFileAndAccountFile(FileUploadReq req, String storeFileObjectKey);

    /**
     * 检查文件id是否合法
     * @param fileIds
     * @param accountId
     * @return
     */
    List<AccountFileDO> checkFileIdLegal(List<Long> fileIds, Long accountId);
}
