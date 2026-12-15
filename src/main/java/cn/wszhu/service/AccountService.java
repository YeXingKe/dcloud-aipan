package cn.wszhu.service;

import cn.wszhu.controller.req.AccountLoginReq;
import cn.wszhu.controller.req.AccountRegisterReq;
import cn.wszhu.dto.AccountDTO;
import org.springframework.web.multipart.MultipartFile;

public interface AccountService {
    void register(AccountRegisterReq req);

    String uploadAvatar(MultipartFile file);

    AccountDTO login(AccountLoginReq req);

    AccountDTO queryDetail(Long id);
}
