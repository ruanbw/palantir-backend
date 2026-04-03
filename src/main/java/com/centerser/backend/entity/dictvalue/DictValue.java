package com.centerser.backend.entity.dictvalue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 字典项实体类
 *
 * @author rbw
 * @date 2026-01-29
 * @version 1.0.0
 * @since 1.0.0
 */
@Data
@TableName("t_dict_value")
@Schema(description = "字典项实体")
public class DictValue {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @TableField("dict_id")
    @Schema(description = "字典类型ID")
    private Long dictId;

    @TableField("dict_label")
    @Schema(description = "显示名称")
    private String dictLabel;

    @TableField("dict_value")
    @Schema(description = "存储值")
    private String dictValue;

    @Schema(description = "备注")
    private String remark;

    @TableField("create_at")
    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @TableField("update_at")
    @Schema(description = "更新时间")
    private LocalDateTime updateAt;
}
