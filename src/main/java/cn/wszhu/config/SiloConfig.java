package cn.wszhu.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 一个基于MinIO实现Silo的对象存储配置
 */

@Data
@ConfigurationProperties(prefix = "silo")
public class SiloConfig {
    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucketName;
    private String avatarBucketName;
    /** 预签名链接有效期，单位秒 */
    private Long preSignExpireSeconds = 3600L;

}