package com.centerser.backend.entity.dict;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 字典类型实体类
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Data
@TableName("t_dict")
@Schema(description = "字典类型实体")
public class Dict {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @TableField("dict_code")
    @Schema(description = "字典编码")
    private String dictCode;

    @Schema(description = "备注")
    private String remark;

    @TableField("create_at")
    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @TableField("update_at")
    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
