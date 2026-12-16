package cn.wszhu.enums;

import lombok.Getter;

public enum BizCodeEnum {
    /**
     * 账号
     */
    ACCOUNT_REPEAT(250001,"账号已经存在"),
    ACCOUNT_UNREGISTER(250002,"账号不存在"),
    ACCOUNT_PWD_ERROR(250003,"账号或者密码错误"),
    ACCOUNT_UNLOGIN(250004,"账号未登录"),
    /**
     * ⽂件操作相关
     */
    FILE_REMOTE_UPLOAD_FAILED(220403, "文件上传失败"),
    FILE_NOT_EXISTS(220404, "⽂件不存在"),
    FILE_RENAME_REPEAT(220405,"⽂件名重复"),
    FILE_DEL_BATCH_ILLEGAL(220406,"⽂件删除参数错误"),
    FILE_TYPE_ERROR( 220407, "⽂件类型错误"),
    FILE_REMOTE_DOWNLOAD_FAILED(220408, "文件下载失败"),
    FILE_REMOTE_DELETE_FAILED(220409, "文件删除失败"),
    FILE_REMOTE_OPERATION_FAILED(220410, "远程存储操作失败"),
    FILE_CHUNK_TASK_NOT_EXISTS( 230408, "分⽚任务不存在"),
    FILE_CHUNK_NOT_ENOUGH( 230409, "分⽚数ᰁ不匹配，合并不够"),
    FILE_STORAGE_NOT_ENOUGH( 240403, "存储空间不⾜"),
    FILE_TARGET_PARENT_ILLEGAL( 250403, "⽬标⽗级⽬录不合法"),
    SHARE_CANCEL_ILLEGAL( 260403, "取消分享失败,参数不合法"),
    SHARE_CODE_ILLEGAL( 260404, "分享码不合法"),
    SHARE_NOT_EXIST( 260405, "分享不存在"),
    SHARE_CANCEL( 260406, "分享已取消"),
    SHARE_EXPIRED( 260407, "分享已过期"),
    SHARE_FILE_ILLEGAL( 260408, "分享的⽂件不合规"),
    FILE_BATCH_UPDATE_ERROR(270101,"文件批量操作错误" );


    @Getter
    private String message;

    @Getter
    private int code;
    private BizCodeEnum(int code, String message){
        this.code = code;
        this.message = message;
    }
}