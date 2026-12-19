package cn.wszhu;

import cn.hutool.crypto.digest.DigestUtil;
import cn.wszhu.config.AccountConfig;
import cn.wszhu.controller.req.FileChunkInitTaskReq;
import cn.wszhu.controller.req.FileChunkMergeReq;
import cn.wszhu.dto.FileChunkDTO;
import cn.wszhu.enums.FolderFlagEnum;
import cn.wszhu.exception.BizException;
import cn.wszhu.mapper.AccountFileMapper;
import cn.wszhu.mapper.FileChunkMapper;
import cn.wszhu.model.AccountFileDO;
import cn.wszhu.model.FileChunkDO;
import cn.wszhu.service.FileChunkService;
import com.amazonaws.services.s3.model.PartSummary;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.FileEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SpringBootTest
@Slf4j
public class FileChunkUploadTest {

    @Autowired
    private FileChunkService fileChunkService;

    @Autowired
    private AccountFileMapper accountFileMapper;

    @Autowired
    private FileChunkMapper fileChunkMapper;

    private final Long accountId = 2133046082547421185L;

    /**
     * 本次要上传的大文件
     */
    private static final String FILE_PATH =
            "D:\\BaiduNetdiskDownload\\1\\03-辅导教材\\全国GIS应用水平考试二级辅导教材.pdf";

    private final File uploadFile = new File(FILE_PATH);

    /**
     * 文件内容 MD5。初始化、合并、查询进度必须使用同一个值
     */
    private final String identifier = DigestUtil.md5Hex(uploadFile);

    /**
     * 分片大小 5MB
     */
    private final long chunkSize = 1024 * 1024 * 5;

    /**
     * 切分文件并上传全部分片
     */
    @Test
    public void testCreateFileChunk() {
        uploadAllParts();
    }

    /**
     * 先确认 Silo 上的分片数量已经齐，再合并
     */
    @Test
    public void testMergeFileChunk() {
        ensureAllPartsUploaded();

        AccountFileDO rootFolder = accountFileMapper.selectOne(new QueryWrapper<AccountFileDO>()
                .eq("account_id", accountId)
                .eq("parent_id", AccountConfig.ROOT_PARENT_ID)
                .eq("is_dir", FolderFlagEnum.YES.getCode()));
        if (rootFolder == null) {
            throw new IllegalStateException("当前账号没有根目录, accountId=" + accountId);
        }

        FileChunkMergeReq req = new FileChunkMergeReq();
        req.setAccountId(accountId)
                .setIdentifier(identifier)
                .setParentId(rootFolder.getId());
        fileChunkService.mergeFileChunk(req);
    }

    /**
     * 查询文件上传进度测试
     */
    @Test
    public void testChunkUploadProgress() {
        FileChunkDTO fileChunkDTO = fileChunkService.listFileChunk(accountId, identifier);
        log.info("查询文件上传进度: finished={}, 已上传分片数={}, 任务分片数={}",
                fileChunkDTO.isFinished(),
                fileChunkDTO.getExitPartList() == null ? 0 : fileChunkDTO.getExitPartList().size(),
                fileChunkDTO.getChunkNum());
    }

    /**
     * 分片没齐就补传。旧任务已经无法续传时，删掉任务后重新上传。
     */
    private void ensureAllPartsUploaded() {
        FileChunkDTO progress = findProgress();
        if (progress != null && progress.isFinished()) {
            log.info("分片已齐，直接合并");
            return;
        }
        if (progress == null || progress.getExitPartList() == null) {
            log.info("没有可续传的分片任务，重新上传");
            deleteChunkTask();
            uploadAllParts();
            return;
        }

        Set<Integer> uploadedPartNumbers = new HashSet<>();
        for (PartSummary part : progress.getExitPartList()) {
            uploadedPartNumbers.add(part.getPartNumber());
        }
        log.info("Silo 已有分片:{}, 任务需要:{}", uploadedPartNumbers.size(), progress.getChunkNum());
        createChunkFiles();
        for (int partNumber = 1; partNumber <= progress.getChunkNum(); partNumber++) {
            if (!uploadedPartNumbers.contains(partNumber)) {
                String uploadUrl = fileChunkService.genPreSignUploadUrl(accountId, identifier, partNumber);
                uploadOnePart(partNumber, uploadUrl);
            }
        }
    }

    private FileChunkDTO findProgress() {
        try {
            return fileChunkService.listFileChunk(accountId, identifier);
        } catch (BizException e) {
            log.info("分片任务不存在:{}", e.getMsg());
            return null;
        }
    }

    private void deleteChunkTask() {
        fileChunkMapper.delete(new QueryWrapper<FileChunkDO>()
                .eq("account_id", accountId)
                .eq("identifier", identifier));
    }

    @SneakyThrows
    private void uploadAllParts() {
        if (!uploadFile.exists() || !uploadFile.isFile()) {
            throw new IllegalStateException("上传文件不存在: " + FILE_PATH);
        }
        List<Path> chunkFiles = createChunkFiles();
        long filesize = uploadFile.length();
        FileChunkInitTaskReq req = new FileChunkInitTaskReq();
        req.setAccountId(accountId)
                .setFilename(uploadFile.getName())
                .setIdentifier(identifier)
                .setTotalSize(filesize)
                .setChunkSize(chunkSize);
        FileChunkDTO fileChunkDTO = fileChunkService.initFileChunkTask(req);
        log.info("初始化分片上传任务:{}", fileChunkDTO);

        for (int i = 0; i < chunkFiles.size(); i++) {
            int partNumber = i + 1;
            String uploadUrl = fileChunkService.genPreSignUploadUrl(accountId, identifier, partNumber);
            uploadOnePart(partNumber, uploadUrl);
        }
    }

    @SneakyThrows
    private List<Path> createChunkFiles() {
        long filesize = uploadFile.length();
        int chunkNum = (int) Math.ceil(filesize * 1.0 / chunkSize);
        Path chunkDir = Path.of(System.getProperty("user.dir"), "temp");
        Files.createDirectories(chunkDir);
        List<Path> chunkFiles = new java.util.ArrayList<>();
        try (FileInputStream fis = new FileInputStream(uploadFile)) {
            byte[] buffer = new byte[(int) chunkSize];
            for (int i = 0; i < chunkNum; i++) {
                int totalRead = 0;
                int bytesRead;
                while (totalRead < chunkSize
                        && (bytesRead = fis.read(buffer, totalRead, (int) chunkSize - totalRead)) != -1) {
                    totalRead += bytesRead;
                }
                if (totalRead == 0) {
                    break;
                }
                Path chunkFile = chunkDir.resolve(uploadFile.getName() + ".part" + (i + 1));
                try (FileOutputStream fos = new FileOutputStream(chunkFile.toFile())) {
                    fos.write(buffer, 0, totalRead);
                }
                chunkFiles.add(chunkFile);
                log.info("创建分片文件:{}，大小{}", chunkFile, totalRead);
            }
        }
        return chunkFiles;
    }

    @SneakyThrows
    private void uploadOnePart(int partNumber, String uploadUrl) {
        Path chunkFile = Path.of(System.getProperty("user.dir"), "temp", uploadFile.getName() + ".part" + partNumber);
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPut httpPut = new HttpPut(uploadUrl);
            httpPut.setHeader("Content-Type", "application/octet-stream");
            httpPut.setEntity(new FileEntity(chunkFile.toFile()));
            try (CloseableHttpResponse response = httpClient.execute(httpPut)) {
                int statusCode = response.getStatusLine().getStatusCode();
                log.info("分片{}上传状态:{}", partNumber, response.getStatusLine());
                if (statusCode != 200) {
                    throw new IllegalStateException("分片上传失败, part=" + partNumber + ", status=" + statusCode);
                }
            }
        }
    }
}
