package com.centerser.backend.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.centerser.backend.entity.common.ApiResult;
import com.centerser.backend.entity.file.FileUploadVo;
import com.centerser.backend.service.FileService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

/**
 * 文件上传接口
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Tag(name = "文件上传", description = "文件上传接口")
@RestController
@RequestMapping("/file")

public class FileUploadController {

    private final FileService fileService;

    public FileUploadController(FileService fileService) {
        this.fileService = fileService;
    }

    /**
     * 上传文件
     * 
     * @param file 文件对象
     * @return 文件上传响应
     */
    @Operation(summary = "上传文件", description = "上传文件，返回文件相对路径")
    @PostMapping("/upload")
    public ApiResult<FileUploadVo> upload(@RequestParam("file") MultipartFile file) {
        String path = fileService.uploadFile(file);
        FileUploadVo response = new FileUploadVo();
        response.setPath(path);
        return ApiResult.success(response);
    }
}
