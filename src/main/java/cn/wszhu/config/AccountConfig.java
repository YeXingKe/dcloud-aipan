package cn.wszhu.config;

public class AccountConfig {
    /**
     * 账号密码加密的盐
     */
    public static final String ACCOUNT_SALT = "wszhu.cn168";
    /**
     * 默认存储空间大小  100MB
     */
    public static final Long DEFAULT_STORAGE_SIZE = 1024 * 1024  * 100L; // 告诉编译器这个值按 long 保存

    /**
     * 根文件夹名称
     */
    public static final String ROOT_FOLDER_NAME = "全部文件夹";

    /**
     * 根文件夹的父ID
     */
    public static final Long ROOT_PARENT_ID = 0L;

}
