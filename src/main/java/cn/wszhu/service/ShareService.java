package cn.wszhu.service;

import cn.wszhu.controller.req.ShareCancelReq;
import cn.wszhu.controller.req.ShareCreateReq;
import cn.wszhu.dto.ShareDTO;

import java.util.List;

public interface ShareService {

    List<ShareDTO> listShare();

    ShareDTO createShare(ShareCreateReq req);

    void cancelShare(ShareCancelReq req);
}
