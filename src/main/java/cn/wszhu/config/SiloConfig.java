package cn.wszhu.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 一个基于MinIO实现Silo的对象存储配置
 */

@Data
@ConfigurationProperties(prefix = "silo")
public class SiloConfig {
    /**
     * Silo的访问地址
     */
    private String endpoint;
    /**
     * Silo的访问
     */
    private String accessKey;
    /**
     * Silo的访问密钥
     */
    private String secretKey;
    /**
     * Silo的存储桶名称
     */
    private String bucketName;
    /**
     * Silo的头像存储桶名称
     */
    private String avatarBucketName;
    /** 预签名链接有效期，单位秒 */
    private Long preSignUrlExpireTime = 3600L;

}