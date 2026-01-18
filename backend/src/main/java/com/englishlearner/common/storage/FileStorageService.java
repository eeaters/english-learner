package com.englishlearner.common.storage;

import com.englishlearner.common.exception.BusinessException;
import com.englishlearner.common.exception.ErrorCode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {
    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);
    private final Path baseDir;

    public FileStorageService(@Value("${file.storage.base-dir:uploads}") String baseDir) {
        this.baseDir = Path.of(baseDir).toAbsolutePath().normalize();
        // 确保基础目录存在
        try {
            Files.createDirectories(this.baseDir);
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "无法创建上传目录");
        }
    }

    public StoredFile store(String owner, MultipartFile file) {
        try {
            Path ownerDir = baseDir.resolve(owner).normalize();
            validatePath(ownerDir);
            Files.createDirectories(ownerDir);

            String original = sanitize(file.getOriginalFilename());
            String filename = "file_" + Instant.now().toEpochMilli() + "_" + UUID.randomUUID() + "_" + original;
            Path target = ownerDir.resolve(filename).normalize();
            validatePath(target);

            file.transferTo(target);
            return new StoredFile(target.toString(), original, file.getSize());
        } catch (IOException ex) {
            log.error("文件保存失败: owner={}, filename={}", owner, file.getOriginalFilename(), ex);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "文件保存失败");
        }
    }

    public StoredFile copyToOwner(String owner, String sourcePath) {
        if (sourcePath == null || sourcePath.isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "源文件路径不能为空");
        }

        Path source = Path.of(sourcePath).toAbsolutePath().normalize();
        validateSourcePath(source);

        try {
            Path ownerDir = baseDir.resolve(owner).normalize();
            validatePath(ownerDir);
            Files.createDirectories(ownerDir);

            String original = sanitize(source.getFileName().toString());
            String filename = "file_" + Instant.now().toEpochMilli() + "_" + UUID.randomUUID() + "_" + original;
            Path target = ownerDir.resolve(filename).normalize();
            validatePath(target);

            Files.copy(source, target);
            return new StoredFile(target.toString(), original, Files.size(target));
        } catch (IOException ex) {
            log.error("文件复制失败: owner={}, sourcePath={}", owner, sourcePath, ex);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "文件复制失败");
        }
    }

    public void deleteIfExists(String path) {
        if (path == null || path.isBlank()) {
            return;
        }
        try {
            Path target = Path.of(path).toAbsolutePath().normalize();
            // 验证路径在允许范围内
            if (target.startsWith(baseDir)) {
                Files.deleteIfExists(target);
            } else {
                log.warn("尝试删除允许范围外的文件: {}", path);
            }
        } catch (IOException ignored) {
        }
    }

    /**
     * 验证目标路径是否在允许的基础目录内
     */
    private void validatePath(Path path) {
        if (!path.startsWith(baseDir)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "非法的文件路径");
        }
    }

    /**
     * 验证源文件路径是否在允许的基础目录内
     */
    private void validateSourcePath(Path path) {
        if (!path.startsWith(baseDir)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "非法的源文件路径");
        }
        if (!Files.exists(path)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "源文件不存在");
        }
        if (!Files.isRegularFile(path)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "源文件不是有效文件");
        }
    }

    /**
     * 清理文件名，移除路径遍历字符
     */
    private String sanitize(String filename) {
        if (filename == null || filename.isBlank()) {
            return "unknown";
        }
        // 只保留文件名部分，移除所有路径
        Path fileName = Path.of(filename).getFileName();
        return fileName == null ? "unknown" : fileName.toString();
    }

    public record StoredFile(String path, String originalFilename, long size) {}
}
