package com.palantir.backend.entity.public_config;

import com.baomidou.mybatisplus.annotation.TableName;
import com.palantir.backend.entity.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 公共配置（MySQL 存储）
 *
 * @author rbw
 * @since 2026-03-27
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_public_config")
@Schema(description = "公共配置")
public class PublicConfig extends BaseEntity {

    /**
     * 充值提示（展示给用户）
     */
    @Schema(description = "充值提示")
    private String rechargeHint;

    // =========================
    // 注册赠送配置
    // =========================

    @Schema(description = "注册赠送余额金额")
    private BigDecimal registerGift;

    // =========================
    // lv1-lv4 配置
    // =========================

    @Schema(description = "lv1 任务总数")
    private Long lv1Task;

    @Schema(description = "lv2 任务总数")
    private Long lv2Task;

    @Schema(description = "lv3 任务总数")
    private Long lv3Task;

    @Schema(description = "lv4 任务总数")
    private Long lv4Task;

    @Schema(description = "lv1 佣金比例百分比（0-100）")
    private BigDecimal lv1CommissionPercent;

    @Schema(description = "lv2 佣金比例百分比（0-100）")
    private BigDecimal lv2CommissionPercent;

    @Schema(description = "lv3 佣金比例百分比（0-100）")
    private BigDecimal lv3CommissionPercent;

    @Schema(description = "lv4 佣金比例百分比（0-100）")
    private BigDecimal lv4CommissionPercent;

    @Schema(description = "lv1 购买制（0=否，1=是）")
    private Long lv1PurchaseRequired;

    @Schema(description = "lv2 购买制（0=否，1=是）")
    private Long lv2PurchaseRequired;

    @Schema(description = "lv3 购买制（0=否，1=是）")
    private Long lv3PurchaseRequired;

    @Schema(description = "lv4 购买制（0=否，1=是）")
    private Long lv4PurchaseRequired;

    @Schema(description = "lv1 最大提现金额（USD）")
    private Long lv1MaxWithdrawAmount;

    @Schema(description = "lv2 最大提现金额（USD）")
    private Long lv2MaxWithdrawAmount;

    @Schema(description = "lv3 最大提现金额（USD）")
    private Long lv3MaxWithdrawAmount;

    @Schema(description = "lv4 最大提现金额（USD）")
    private Long lv4MaxWithdrawAmount;

    @JsonAlias("lv1SpecialTaskHtml")
    @Schema(description = "lv1 特殊任务")
    private Long lv1SpecialTask;

    @JsonAlias("lv2SpecialTaskHtml")
    @Schema(description = "lv2 特殊任务")
    private Long lv2SpecialTask;

    @JsonAlias("lv3SpecialTaskHtml")
    @Schema(description = "lv3 特殊任务")
    private Long lv3SpecialTask;

    @JsonAlias("lv4SpecialTaskHtml")
    @Schema(description = "lv4 特殊任务")
    private Long lv4SpecialTask;

    // =========================
    // s1-s4 配置
    // =========================

    @Schema(description = "s1 任务总数")
    private Long s1Task;

    @Schema(description = "s2 任务总数")
    private Long s2Task;

    @Schema(description = "s3 任务总数")
    private Long s3Task;

    @Schema(description = "s4 任务总数")
    private Long s4Task;

    @Schema(description = "s1 佣金比例百分比（0-100）")
    private BigDecimal s1CommissionPercent;

    @Schema(description = "s2 佣金比例百分比（0-100）")
    private BigDecimal s2CommissionPercent;

    @Schema(description = "s3 佣金比例百分比（0-100）")
    private BigDecimal s3CommissionPercent;

    @Schema(description = "s4 佣金比例百分比（0-100）")
    private BigDecimal s4CommissionPercent;

    @Schema(description = "s1 购买制（0=否，1=是）")
    private Long s1PurchaseRequired;

    @Schema(description = "s2 购买制（0=否，1=是）")
    private Long s2PurchaseRequired;

    @Schema(description = "s3 购买制（0=否，1=是）")
    private Long s3PurchaseRequired;

    @Schema(description = "s4 购买制（0=否，1=是）")
    private Long s4PurchaseRequired;

    @Schema(description = "s1 最大提现金额（USD）")
    private Long s1MaxWithdrawAmount;

    @Schema(description = "s2 最大提现金额（USD）")
    private Long s2MaxWithdrawAmount;

    @Schema(description = "s3 最大提现金额（USD）")
    private Long s3MaxWithdrawAmount;

    @Schema(description = "s4 最大提现金额（USD）")
    private Long s4MaxWithdrawAmount;

    @JsonAlias("s1SpecialTaskHtml")
    @Schema(description = "s1 特殊任务")
    private Long s1SpecialTask;

    @JsonAlias("s2SpecialTaskHtml")
    @Schema(description = "s2 特殊任务")
    private Long s2SpecialTask;

    @JsonAlias("s3SpecialTaskHtml")
    @Schema(description = "s3 特殊任务")
    private Long s3SpecialTask;

    @JsonAlias("s4SpecialTaskHtml")
    @Schema(description = "s4 特殊任务")
    private Long s4SpecialTask;

    // =========================
    // 通用配置
    // =========================

    @Schema(description = "优化最低余额（0或null表示不限制）")
    private BigDecimal optimizationMinBalance;

    @Schema(description = "最低工作")
    private Long minWork;

    @Schema(description = "最低提现金额（USD）")
    private Long minWithdrawAmount;

    @Schema(description = "每日提现所需完成任务组数，0或空表示不限制")
    private Long withdrawDailyTaskGroupMin;

    @Schema(description = "上级反佣百分比（0-100）")
    private BigDecimal parentRebatePercent;

    @JsonAlias("registerGuideHtml")
    @Schema(description = "注册引导")
    private String registerGuide;

    @Schema(description = "商品低比重百分比（0-100）")
    private BigDecimal productLowWeightPercent;

    @Schema(description = "商品高百分比（0-100）")
    private BigDecimal productHighPercent;

    // =========================
    // 弹窗（1-3）
    // =========================

    @Schema(description = "弹窗1 是否弹出")
    private Boolean popup1Enabled;

    @JsonAlias("popup1Html")
    @Schema(description = "弹窗1 内容")
    private String popup1Content;

    @Schema(description = "弹窗2 是否弹出")
    private Boolean popup2Enabled;

    @JsonAlias("popup2Html")
    @Schema(description = "弹窗2 内容")
    private String popup2Content;

    @Schema(description = "弹窗3 是否弹出")
    private Boolean popup3Enabled;

    @JsonAlias("popup3Html")
    @Schema(description = "弹窗3 内容")
    private String popup3Content;

    // =========================
    // 文档（HTML）
    // =========================

    @JsonAlias("userAgreementHtml")
    @Schema(description = "用户协议")
    private String userAgreement;

    @JsonAlias("faqHtml")
    @Schema(description = "常见问题")
    private String faq;

    @JsonAlias("privacyPolicyHtml")
    @Schema(description = "隐私政策")
    private String privacyPolicy;

    @JsonAlias("termsHtml")
    @Schema(description = "条款")
    private String terms;

    /**
     * 根据档位键获取对应的任务总数（分母）。
     * tier 取值：lv1/lv2/lv3/lv4/s1/s2/s3/s4；未匹配时返回 0。
     */
    public long getTaskByTier(String tier) {
        if (tier == null) return 0;
        return switch (tier) {
            case "lv1" -> lv1Task != null ? lv1Task : 0;
            case "lv2" -> lv2Task != null ? lv2Task : 0;
            case "lv3" -> lv3Task != null ? lv3Task : 0;
            case "lv4" -> lv4Task != null ? lv4Task : 0;
            case "s1" -> s1Task != null ? s1Task : 0;
            case "s2" -> s2Task != null ? s2Task : 0;
            case "s3" -> s3Task != null ? s3Task : 0;
            case "s4" -> s4Task != null ? s4Task : 0;
            default -> 0;
        };
    }

    /**
     * 根据档位键获取对应的最大提现金额（USD）。
     * tier 取值：lv1/lv2/lv3/lv4/s1/s2/s3/s4；未匹配时返回 0。
     */
    public long getMaxWithdrawAmountByTier(String tier) {
        if (tier == null) return 0;
        return switch (tier) {
            case "lv1" -> lv1MaxWithdrawAmount != null ? lv1MaxWithdrawAmount : 0;
            case "lv2" -> lv2MaxWithdrawAmount != null ? lv2MaxWithdrawAmount : 0;
            case "lv3" -> lv3MaxWithdrawAmount != null ? lv3MaxWithdrawAmount : 0;
            case "lv4" -> lv4MaxWithdrawAmount != null ? lv4MaxWithdrawAmount : 0;
            case "s1" -> s1MaxWithdrawAmount != null ? s1MaxWithdrawAmount : 0;
            case "s2" -> s2MaxWithdrawAmount != null ? s2MaxWithdrawAmount : 0;
            case "s3" -> s3MaxWithdrawAmount != null ? s3MaxWithdrawAmount : 0;
            case "s4" -> s4MaxWithdrawAmount != null ? s4MaxWithdrawAmount : 0;
            default -> 0;
        };
    }
}
