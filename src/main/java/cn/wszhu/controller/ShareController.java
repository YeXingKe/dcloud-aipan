package cn.wszhu.controller;

import cn.wszhu.controller.req.ShareCancelReq;
import cn.wszhu.controller.req.ShareCreateReq;
import cn.wszhu.dto.ShareDTO;
import cn.wszhu.interceptor.LoginInterceptor;
import cn.wszhu.service.ShareService;
import cn.wszhu.util.JsonData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/share/v1")
public class ShareController {


    @Autowired
    private ShareService shareService;

    /**
     * 获取我的个人分享列表接口
     */
    @GetMapping("list")
    public JsonData list(){
        List<ShareDTO> list = shareService.listShare();
        return JsonData.buildSuccess(list);
    }

    /**
     * 创建分享链接
     */
    @PostMapping("create")
    public JsonData create(@RequestBody ShareCreateReq req){

        req.setAccountId(LoginInterceptor.threadLocal.get().getId());

        ShareDTO shareDTO = shareService.createShare(req);

        return JsonData.buildSuccess(shareDTO);
    }


    /**
     * 取消分享
     */
    @PostMapping("cancel")
    public JsonData cancel(@RequestBody ShareCancelReq req){

        req.setAccountId(LoginInterceptor.threadLocal.get().getId());

        shareService.cancelShare(req);

        return JsonData.buildSuccess();
    }


}