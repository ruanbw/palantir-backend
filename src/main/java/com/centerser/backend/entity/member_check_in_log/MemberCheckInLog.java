package com.centerser.backend.entity.member_check_in_log;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.centerser.backend.entity.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会员签到日志
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_member_check_in_log")
public class MemberCheckInLog extends BaseEntity {

    @TableField("member_id")
    private Long memberId;

    @TableField("check_in_date")
    private LocalDate checkInDate;

    @TableField("check_in_at")
    private LocalDateTime checkInAt;

    /**
     * 签到来源：admin/system/member 等（可扩展）
     */
    @TableField("source")
    private String source;

    @TableField("remark")
    private String remark;
}

