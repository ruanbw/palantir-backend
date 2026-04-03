package com.centerser.backend.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.centerser.backend.service.FileService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    private static final Logger log = LoggerFactory.getLogger(FileServiceImpl.class);
    
    /**
     * 上传文件夹名称
     */
    private static final String UPLOAD_DIR = "/upload";
    
    /**
     * 项目根目录路径
     */
    private final String projectRootPath;

    public FileServiceImpl() {
        // 获取项目根目录（jar包运行时为jar包所在目录，开发时为项目根目录）
        String userDir = System.getProperty("user.dir");
        this.projectRootPath = userDir;
        
        // 确保 upload 目录存在
        ensureUploadDirectoryExists();
    }

    @Override
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }

        try {
            // 生成日期目录（年/月/日）
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String uniqueFilename = UUID.randomUUID().toString() + extension;
            
            // 构建完整路径
            String relativePath = UPLOAD_DIR + "/" + dateDir + "/" + uniqueFilename;
            Path fullPath = Paths.get(projectRootPath, relativePath);
            
            // 确保目录存在
            Files.createDirectories(fullPath.getParent());
            
            // 保存文件
            Files.copy(file.getInputStream(), fullPath);
            
            log.info("文件上传成功: {}", relativePath);
            return relativePath;
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 确保 upload 目录存在
     */
    private void ensureUploadDirectoryExists() {
        try {
            Path uploadPath = Paths.get(projectRootPath, UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("创建上传目录: {}", uploadPath);
            }
        } catch (IOException e) {
            log.error("创建上传目录失败", e);
            throw new RuntimeException("创建上传目录失败: " + e.getMessage());
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }
}

