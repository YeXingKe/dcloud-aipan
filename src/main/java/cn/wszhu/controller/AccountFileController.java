package cn.wszhu.controller;

import cn.wszhu.controller.req.FileUpdateReq;
import cn.wszhu.controller.req.FileUploadReq;
import cn.wszhu.controller.req.FolderCreateReq;
import cn.wszhu.dto.AccountFileDTO;
import cn.wszhu.dto.FolderTreeNodeDTO;
import cn.wszhu.interceptor.LoginInterceptor;
import cn.wszhu.service.AccountFileService;
import cn.wszhu.util.JsonData;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/file/v1")
public class AccountFileController {

    @Autowired
    private AccountFileService accountFileService;


    /**
     * 查询文件列表接口
     */
    @GetMapping("list")
    public JsonData list(@RequestParam(value = "parent_id")Long parentId){
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        List<AccountFileDTO> list = accountFileService.listFile(accountId,parentId);
        return JsonData.buildSuccess(list);
    }


    /**
     * 创建文件夹
     */
    @PostMapping("create_folder")
    public JsonData createFolder(@RequestBody FolderCreateReq req){
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId);
        accountFileService.createFolder(req);
        return JsonData.buildSuccess();
    }


    /**
     * 文件重命名
     */
    @PostMapping("rename_file")
    public JsonData renameFile(@RequestBody FileUpdateReq req){
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId);
        accountFileService.renameFile(req);
        return JsonData.buildSuccess();
    }

    /**
     * 文件树接口
     */
    @GetMapping("/folder/tree")
    @Operation(summary = "获取文件树", description = "获取文件和文件夹的树形结构")
    public JsonData folderTree() {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        List<FolderTreeNodeDTO> list = accountFileService.folderTree(accountId);
        return JsonData.buildSuccess(list);
    }

    /**
     * 普通小文件上传接口
     */
    @PostMapping("upload")
    @Operation(summary = "普通小文件上传", description = "普通小文件上传")
    public JsonData upload(FileUploadReq req) {
        req.setAccountId(LoginInterceptor.threadLocal.get().getId());
        accountFileService.fileUpload(req);
        return JsonData.buildSuccess();
    }
}