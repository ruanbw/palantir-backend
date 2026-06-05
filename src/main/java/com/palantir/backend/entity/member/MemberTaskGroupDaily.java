package com.palantir.backend.entity.member;

import com.baomidou.mybatisplus.annotation.TableName;
import com.palantir.backend.entity.common.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 会员每日任务组完成统计
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member_task_group_daily")
@Schema(description = "会员每日任务组完成统计")
public class MemberTaskGroupDaily extends BaseEntity {

    @Schema(description = "会员ID")
    private Long memberId;

    @Schema(description = "统计日期")
    private LocalDate statDate;

    @Schema(description = "当天完成任务组数")
    private Integer completedGroups;
}
