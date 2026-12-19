package cn.wszhu.controller;

//import cn.wszhu.config.SiloConfig;
//import cn.wszhu.enums.BizCodeEnum;
//import cn.wszhu.exception.BizException;
//import cn.wszhu.util.CommonUtil;
//import cn.wszhu.util.JsonData;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.Parameter;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import com.amazonaws.HttpMethod;
//import com.amazonaws.services.s3.AmazonS3;
//import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
//import com.amazonaws.services.s3.model.ObjectMetadata;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.InputStream;
//import java.net.URL;
//import java.util.Date;
//import java.util.LinkedHashMap;
//import java.util.Map;
//
//@Tag(name = "测试模块", description = "Silo 文件存储上传测试")
//@RequestMapping("/api/v1")
//@RestController
//public class TestController {
//
//    private final AmazonS3 amazonS3;
//    private final SiloConfig siloConfig;
//
//    public TestController(AmazonS3 amazonS3, SiloConfig siloConfig) {
//        this.amazonS3 = amazonS3;
//        this.siloConfig = siloConfig;
//    }
//
//    /**
//     * 上传文件到 Silo，并返回带过期时间的下载链接。
//     */
//    @Operation(summary = "上传文件到 Silo", description = "上传文件到 Silo，并返回带过期时间的预签名下载链接")
//    @PostMapping("/upload")
//    public JsonData upload(@Parameter(description = "上传的文件") @RequestParam("file") MultipartFile file) {
//        String originalFilename = file.getOriginalFilename();
//        if (file.isEmpty() || originalFilename == null || !originalFilename.contains(".")) {
//            throw new BizException(BizCodeEnum.FILE_TYPE_ERROR);
//        }
//
//        String objectKey = CommonUtil.getFilePath(originalFilename);
//        String bucketName = siloConfig.getBucketName();
//        try (InputStream inputStream = file.getInputStream()) {
//            if (!amazonS3.doesBucketExistV2(bucketName)) {
//                amazonS3.createBucket(bucketName);
//            }
//
//            ObjectMetadata metadata = new ObjectMetadata();
//            metadata.setContentLength(file.getSize());
//            if (file.getContentType() != null) {
//                metadata.setContentType(file.getContentType());
//            }
//            amazonS3.putObject(bucketName, objectKey, inputStream, metadata);
//
//            long expireSeconds = siloConfig.getPreSignExpireSeconds();
//            Date expiration = new Date(System.currentTimeMillis() + expireSeconds * 1000L);
//            GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(bucketName, objectKey)
//                    .withMethod(HttpMethod.GET)
//                    .withExpiration(expiration);
//            URL url = amazonS3.generatePresignedUrl(request);
//
//            Map<String, Object> data = new LinkedHashMap<>();
//            data.put("bucket", bucketName);
//            data.put("objectKey", objectKey);
//            data.put("expireSeconds", expireSeconds);
//            data.put("url", url.toString());
//            return JsonData.buildSuccess(data);
//        } catch (BizException e) {
//            throw e;
//        } catch (Exception e) {
//            throw new BizException(BizCodeEnum.FILE_REMOTE_UPLOAD_FAILED, e);
//        }
//    }
//}
