package com.centerser.backend.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务
 * @author rbw
 * @since 2026-01-14
 */
public interface FileService {
    /**
     * 上传文件
     * @param file 文件
     * @return 相对路径
     */
    String uploadFile(MultipartFile file);
}

