package com.centerser.backend.entity.file;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 文件上传响应实体
 * 
 * @author rbw
 * @since 2026-01-14
 */
@Schema(description = "文件上传响应实体")
@Data
public class FileUploadVo {
    /**
     * 文件相对路径
     */
    @Schema(description = "文件相对路径", example = "/upload/2026/01/05/xxx.png")
    private String path;
}
