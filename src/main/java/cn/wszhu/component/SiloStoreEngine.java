package cn.wszhu.component;

import cn.wszhu.enums.BizCodeEnum;
import cn.wszhu.exception.BizException;
import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.*;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Silo 文件存储引擎。Silo 兼容 S3，通过 AmazonS3 客户端访问。
 */
@Component
@Slf4j
public class SiloStoreEngine implements StoreEngine {

    @Resource
    private AmazonS3Client amazonS3Client;

    private final Map<String, Boolean> bucketCache = new ConcurrentHashMap<>();

    /**
     * 检查存储桶是否存在。
     *
     * @param bucketName 存储桶的名称
     * @return 存储桶是否存在
     */
    @Override
    public boolean bucketExists(String bucketName) {
        return bucketCache.computeIfAbsent(bucketName, key ->
                execute("检查 bucket " + key + " 是否存在", BizCodeEnum.FILE_REMOTE_OPERATION_FAILED,
                        () -> amazonS3Client.doesBucketExistV2(key)));
    }

    /**
     * 删除存储桶。
     *
     * @param bucketName 存储桶的名称
     * @return 存储桶是否删除成功，桶不存在时返回 false
     */
    @Override
    public boolean removeBucket(String bucketName) {
        if (!bucketExists(bucketName)) {
            return false;
        }
        execute("删除 bucket " + bucketName, BizCodeEnum.FILE_REMOTE_OPERATION_FAILED, () -> {
            amazonS3Client.deleteBucket(bucketName);
            return null;
        });
        bucketCache.remove(bucketName);
        return true;
    }

    /**
     * 创建存储桶。
     *
     * @param bucketName 存储桶的名称
     */
    @Override
    public void createBucket(String bucketName) {
        log.info("创建 bucket: {}", bucketName);
        if (bucketExists(bucketName)) {
            log.info("bucket 已存在");
            return;
        }
        execute("创建 bucket " + bucketName, BizCodeEnum.FILE_REMOTE_OPERATION_FAILED, () -> {
            amazonS3Client.createBucket(bucketName);
            return null;
        });
        bucketCache.put(bucketName, true);
    }

    /**
     * 获取所有存储桶。
     *
     * @return 所有存储桶列表
     */
    @Override
    public List<Bucket> getAllBucket() {
        return execute("获取所有 bucket", BizCodeEnum.FILE_REMOTE_OPERATION_FAILED,
                amazonS3Client::listBuckets);
    }

    /**
     * 列出存储桶中的对象。
     *
     * @param bucketName 存储桶的名称
     * @return 桶中所有对象摘要的列表，桶不存在时返回空列表
     */
    @Override
    public List<S3ObjectSummary> listObjects(String bucketName) {
        if (!bucketExists(bucketName)) {
            return List.of();
        }
        return execute("列出 bucket " + bucketName + " 中的对象", BizCodeEnum.FILE_REMOTE_OPERATION_FAILED,
                () -> amazonS3Client.listObjects(bucketName).getObjectSummaries());
    }

    /**
     * 检查对象是否存在。
     *
     * @param bucketName 存储桶的名称
     * @param objectKey  对象的键
     * @return 对象是否存在
     */
    @Override
    public boolean doesObjectExist(String bucketName, String objectKey) {
        if (!bucketExists(bucketName)) {
            return false;
        }
        return execute("检查 bucket " + bucketName + " 中对象 " + objectKey + " 是否存在",
                BizCodeEnum.FILE_REMOTE_OPERATION_FAILED,
                () -> amazonS3Client.doesObjectExist(bucketName, objectKey));
    }

    /**
     * 上传文件到存储桶。
     *
     * @param bucketName    存储桶的名称
     * @param objectKey     对象的键
     * @param localFileName 本地文件的路径
     * @return 上传是否成功，桶不存在时返回 false
     */
    @Override
    public boolean upload(String bucketName, String objectKey, String localFileName) {
        if (!bucketExists(bucketName)) {
            return false;
        }
        execute("上传文件到 bucket " + bucketName, BizCodeEnum.FILE_REMOTE_UPLOAD_FAILED,
                () -> amazonS3Client.putObject(bucketName, objectKey, new File(localFileName)));
        return true;
    }

    /**
     * 上传文件到存储桶。
     *
     * @param bucketName 存储桶的名称
     * @param objectKey  对象的键
     * @param file       文件
     * @return 上传是否成功，桶不存在时返回 false
     */
    @Override
    public boolean upload(String bucketName, String objectKey, MultipartFile file) {
        if (!bucketExists(bucketName)) {
            return false;
        }
        execute("上传文件到 bucket " + bucketName, BizCodeEnum.FILE_REMOTE_UPLOAD_FAILED, () -> {
            try (InputStream inputStream = file.getInputStream()) {
                ObjectMetadata objectMetadata = new ObjectMetadata();
                objectMetadata.setContentType(file.getContentType());
                objectMetadata.setContentLength(file.getSize());
                amazonS3Client.putObject(bucketName, objectKey, inputStream, objectMetadata);
            }
            return null;
        });
        return true;
    }

    /**
     * 从存储桶中删除对象。
     *
     * @param bucketName 存储桶的名称
     * @param objectKey  对象的键
     * @return 删除是否成功，桶不存在时返回 false
     */
    @Override
    public boolean delete(String bucketName, String objectKey) {
        if (!bucketExists(bucketName)) {
            return false;
        }
        execute("删除 bucket " + bucketName + " 中的对象 " + objectKey, BizCodeEnum.FILE_REMOTE_DELETE_FAILED,
                () -> {
                    amazonS3Client.deleteObject(bucketName, objectKey);
                    return null;
                });
        return true;
    }

    /**
     * 获取对象的下载 URL。
     *
     * @param bucketName     存储桶的名称
     * @param remoteFileName 对象的键
     * @param timeout        超时时间
     * @param unit           超时时间单位
     * @return 对象的下载 URL
     */
    @Override
    public String getDownloadUrl(String bucketName, String remoteFileName, long timeout, TimeUnit unit) {
        return execute("生成 bucket " + bucketName + " 中对象 " + remoteFileName + " 的下载 URL",
                BizCodeEnum.FILE_REMOTE_DOWNLOAD_FAILED, () -> {
                    Date expiration = new Date(System.currentTimeMillis() + unit.toMillis(timeout));
                    return amazonS3Client.generatePresignedUrl(bucketName, remoteFileName, expiration).toString();
                });
    }

    /**
     * 将对象下载到 HttpServletResponse 中。
     *
     * @param bucketName 存储桶的名称
     * @param objectKey  对象的键
     * @param response   HttpServletResponse
     */
    @Override
    public void download2Response(String bucketName, String objectKey, HttpServletResponse response) {
        execute("下载 bucket " + bucketName + " 中对象 " + objectKey, BizCodeEnum.FILE_REMOTE_DOWNLOAD_FAILED, () -> {
            try (S3Object s3Object = amazonS3Client.getObject(bucketName, objectKey)) {
                response.setHeader("Content-Disposition",
                        "attachment;filename=" + objectKey.substring(objectKey.lastIndexOf("/") + 1));
                response.setContentType("application/force-download");
                response.setCharacterEncoding("UTF-8");
                StreamUtils.copy(s3Object.getObjectContent(), response.getOutputStream());
            }
            return null;
        });
    }

    /**
     * 列出分片上传的分片。
     * @param bucketName 存储桶名称
     * @param objectKey 对象名称
     * @param uploadId 分片上传ID
     * @return
     */
    @Override
    public PartListing listMultipart(String bucketName, String objectKey, String uploadId) {
        try {
            ListPartsRequest request = new ListPartsRequest(bucketName, objectKey, uploadId);
            return amazonS3Client.listParts(request);
        } catch (Exception e) {
            log.error("errorMsg={}", e);
            return null;
        }
    }

    /**
     * 初始化分片上传任务。
     * @param bucketName 存储桶名称
     * @param objectKey 对象名称
     * @param metadata 对象元数据
     * @return
     */
    @Override
    public InitiateMultipartUploadResult initMultipartUploadTask(String bucketName, String objectKey, ObjectMetadata metadata) {
        try {
            InitiateMultipartUploadRequest request = new InitiateMultipartUploadRequest(bucketName, objectKey, metadata);
            return amazonS3Client.initiateMultipartUpload(request);
        } catch (Exception e) {
            log.error("errorMsg={}", e);
            return null;
        }
    }

    /**
     * 生成预签名URL。
     * @param bucketName 存储桶名称
     * @param objectKey 对象名称
     * @param httpMethod HTTP方法
     * @param expiration 过期时间
     * @param params 请求参数
     * @return
     */
    @Override
    public URL genePreSignedUrl(String bucketName, String objectKey, HttpMethod httpMethod, Date expiration, Map<String, Object> params) {
        try {
            GeneratePresignedUrlRequest genePreSignedUrlReq =
                    new GeneratePresignedUrlRequest(bucketName, objectKey, httpMethod)
                            .withExpiration(expiration);
            //遍历params作为参数加到genePreSignedUrlReq里面，比如 添加上传ID和分片编号作为请求参数
            //genePreSignedUrlReq.addRequestParameter("uploadId", uploadId);
            //genePreSignedUrlReq.addRequestParameter("partNumber", String.valueOf(i));
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                genePreSignedUrlReq.addRequestParameter(entry.getKey(), String.valueOf(entry.getValue()));
            }
            // 生成并获取预签名URL
            return amazonS3Client.generatePresignedUrl(genePreSignedUrlReq);
        } catch (Exception e) {
            log.error("errorMsg={}", e);
            return null;
        }
    }

    /**
     * 合并分片上传的分片。
     * @param bucketName 存储桶名称
     * @param objectKey 对象名称
     * @param uploadId 分片上传ID
     * @param partETags 分片ETags
     * @return
     */
    @Override
    public CompleteMultipartUploadResult mergeChunks(String bucketName, String objectKey, String uploadId, List<PartETag> partETags) {
        CompleteMultipartUploadRequest request = new CompleteMultipartUploadRequest(bucketName, objectKey, uploadId, partETags);
        return amazonS3Client.completeMultipartUpload(request);

    }
    /**
     * 统一执行 Silo 操作，异常统一记录日志并包装为 BizException 抛出。
     *
     * @param action     操作描述，用于日志与异常信息
     * @param errorCode  失败时对应的业务错误码
     * @param operation  具体的 Silo 操作
     * @param <T>        返回值类型
     * @return 操作结果
     */
    private <T> T execute(String action, BizCodeEnum errorCode, SiloOperation<T> operation) {
        try {
            return operation.call();
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("Silo {} 失败: {}", action, e.getMessage(), e);
            throw new BizException(errorCode, e);
        }
    }

    @FunctionalInterface
    private interface SiloOperation<T> {
        T call() throws Exception;
    }
}
