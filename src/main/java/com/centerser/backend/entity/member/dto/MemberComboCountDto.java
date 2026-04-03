package com.centerser.backend.entity.member.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 修改会员组合次数 DTO
 */
@Data
@Schema(description = "修改会员组合次数 DTO")
public class MemberComboCountDto {

    @NotNull(message = "组合次数不能为空")
    @Min(value = 0, message = "组合次数不能为负数")
    @Schema(description = "组合次数（连单要执行的重复规则次数）", example = "1")
    private Integer comboCount;
}
