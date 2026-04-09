package com.centerser.backend.entity.member.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 会员任务进度VO
 */
@Data
@Schema(description = "会员任务进度VO")
public class MemberTaskProgressVo {

    @Schema(description = "VIP等级ID")
    private Long vipLevel;

    @Schema(description = "VIP等级标签")
    private String vipLevelLabel;

    @Schema(description = "VIP等级备注")
    private String vipLevelRemark;

    @Schema(description = "当前已完成任务数")
    private Integer completedTasks;

    @Schema(description = "该VIP等级任务总数")
    private Long totalTasks;

    @Schema(description = "任务进度百分比（如：45.50）")
    private String taskProgressPercent;

    @Schema(description = "已完成任务组数（历史累计）")
    private Integer completedTaskGroups;

    @Schema(description = "是否可以优化")
    private Boolean canOptimize;

    @Schema(description = "不能优化的原因")
    private String cannotOptimizeReason;
}
