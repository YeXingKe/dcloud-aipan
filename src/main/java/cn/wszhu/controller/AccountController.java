package cn.wszhu.controller;

import cn.wszhu.config.Knife4jConfig;
import cn.wszhu.controller.req.AccountLoginReq;
import cn.wszhu.controller.req.AccountRegisterReq;
import cn.wszhu.dto.AccountDTO;
import cn.wszhu.interceptor.LoginInterceptor;
import cn.wszhu.service.AccountService;
import cn.wszhu.util.JsonData;
import cn.wszhu.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "用户账户模块", description = "用户注册、登录、头像上传、用户详情查询")
@RestController
@RequestMapping("/api/account/v1")
public class AccountController {


    @Autowired
    private AccountService accountService;

    /**
     * 注册接口
     */
    @Operation(summary = "用户注册", description = "使用用户名、密码、手机号等信息注册账号")
    @PostMapping("register")
    public JsonData register(@RequestBody AccountRegisterReq req){
        accountService.register(req);
        return JsonData.buildSuccess();
    }


    /**
     * 头像上传接口
     */
    @Operation(summary = "上传头像", description = "上传用户头像文件，返回头像访问地址")
    @PostMapping("upload_avatar")
    public JsonData uploadAvatar(@Parameter(description = "头像文件") @RequestParam("file") MultipartFile file){

        String url = accountService.uploadAvatar(file);

        return JsonData.buildSuccess(url);
    }


    /**
     * 登录模块
     */
    @Operation(summary = "用户登录", description = "使用手机号和密码登录，登录成功后返回 JWT token")
    @PostMapping("login")
    public JsonData login(@RequestBody AccountLoginReq req){

        AccountDTO accountDTO = accountService.login(req);

        //生成token jwt ssm  一般前端存储在localStorage里面，或 sessionStorage里面
        String token = JwtUtil.geneLoginJWT(accountDTO);

        return JsonData.buildSuccess(token);
    }

    /**
     * 获取用户详情接口
     */
    @Operation(summary = "获取用户详情", description = "根据请求头中的 token 获取当前登录用户的详情信息")
    @SecurityRequirement(name = Knife4jConfig.TOKEN_SECURITY_SCHEME)
    @GetMapping("detail")
    public JsonData detail(){

        AccountDTO accountDTO = accountService.queryDetail(LoginInterceptor.threadLocal.get().getId());

        return JsonData.buildSuccess(accountDTO);
    }

}