package com.centerser.backend.entity.public_config;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 公共配置（Redis 读写对象；后续在此扩展业务字段）
 *
 * @author rbw
 * @since 2026-03-27
 */
@Data
@Schema(description = "公共配置")
public class PublicConfig {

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
    private long lv1Task;

    @Schema(description = "lv2 任务总数")
    private long lv2Task;

    @Schema(description = "lv3 任务总数")
    private long lv3Task;

    @Schema(description = "lv4 任务总数")
    private long lv4Task;

    @Schema(description = "lv1 佣金比例百分比（0-100 整数）")
    private long lv1CommissionPercent;

    @Schema(description = "lv2 佣金比例百分比（0-100 整数）")
    private long lv2CommissionPercent;

    @Schema(description = "lv3 佣金比例百分比（0-100 整数）")
    private long lv3CommissionPercent;

    @Schema(description = "lv4 佣金比例百分比（0-100 整数）")
    private long lv4CommissionPercent;

    @Schema(description = "lv1 购买制（0=否，1=是）")
    private long lv1PurchaseRequired;

    @Schema(description = "lv2 购买制（0=否，1=是）")
    private long lv2PurchaseRequired;

    @Schema(description = "lv3 购买制（0=否，1=是）")
    private long lv3PurchaseRequired;

    @Schema(description = "lv4 购买制（0=否，1=是）")
    private long lv4PurchaseRequired;

    @Schema(description = "lv1 最高任务数")
    private long lv1TaskMax;

    @Schema(description = "lv2 最高任务数")
    private long lv2TaskMax;

    @Schema(description = "lv3 最高任务数")
    private long lv3TaskMax;

    @Schema(description = "lv4 最高任务数")
    private long lv4TaskMax;

    @JsonAlias("lv1SpecialTaskHtml")
    @Schema(description = "lv1 特殊任务")
    private long lv1SpecialTask;

    @JsonAlias("lv2SpecialTaskHtml")
    @Schema(description = "lv2 特殊任务")
    private long lv2SpecialTask;

    @JsonAlias("lv3SpecialTaskHtml")
    @Schema(description = "lv3 特殊任务")
    private long lv3SpecialTask;

    @JsonAlias("lv4SpecialTaskHtml")
    @Schema(description = "lv4 特殊任务")
    private long lv4SpecialTask;

    // =========================
    // s1-s4 配置
    // =========================

    @Schema(description = "s1 任务总数")
    private long s1Task;

    @Schema(description = "s2 任务总数")
    private long s2Task;

    @Schema(description = "s3 任务总数")
    private long s3Task;

    @Schema(description = "s4 任务总数")
    private long s4Task;

    @Schema(description = "s1 佣金比例百分比（0-100 整数）")
    private long s1CommissionPercent;

    @Schema(description = "s2 佣金比例百分比（0-100 整数）")
    private long s2CommissionPercent;

    @Schema(description = "s3 佣金比例百分比（0-100 整数）")
    private long s3CommissionPercent;

    @Schema(description = "s4 佣金比例百分比（0-100 整数）")
    private long s4CommissionPercent;

    @Schema(description = "s1 购买制（0=否，1=是）")
    private long s1PurchaseRequired;

    @Schema(description = "s2 购买制（0=否，1=是）")
    private long s2PurchaseRequired;

    @Schema(description = "s3 购买制（0=否，1=是）")
    private long s3PurchaseRequired;

    @Schema(description = "s4 购买制（0=否，1=是）")
    private long s4PurchaseRequired;

    @Schema(description = "s1 最高任务数")
    private long s1TaskMax;

    @Schema(description = "s2 最高任务数")
    private long s2TaskMax;

    @Schema(description = "s3 最高任务数")
    private long s3TaskMax;

    @Schema(description = "s4 最高任务数")
    private long s4TaskMax;

    @JsonAlias("s1SpecialTaskHtml")
    @Schema(description = "s1 特殊任务")
    private long s1SpecialTask;

    @JsonAlias("s2SpecialTaskHtml")
    @Schema(description = "s2 特殊任务")
    private long s2SpecialTask;

    @JsonAlias("s3SpecialTaskHtml")
    @Schema(description = "s3 特殊任务")
    private long s3SpecialTask;

    @JsonAlias("s4SpecialTaskHtml")
    @Schema(description = "s4 特殊任务")
    private long s4SpecialTask;

    // =========================
    // 通用配置
    // =========================

    @Schema(description = "最低工作")
    private long minWork;

    @Schema(description = "最低提现金额（USD）")
    private long minWithdrawAmount;

    @Schema(description = "上级反佣百分比（0-100 整数）")
    private long parentRebatePercent;

    @JsonAlias("registerGuideHtml")
    @Schema(description = "注册引导")
    private String registerGuide;

    @Schema(description = "商品低比重百分比（0-100 整数）")
    private long productLowWeightPercent;

    @Schema(description = "商品高百分比（0-100 整数）")
    private long productHighPercent;

    // =========================
    // 弹窗（1-3）
    // =========================

    @Schema(description = "弹窗1 是否弹出")
    private boolean popup1Enabled;

    @JsonAlias("popup1Html")
    @Schema(description = "弹窗1 内容")
    private String popup1Content;

    @Schema(description = "弹窗2 是否弹出")
    private boolean popup2Enabled;

    @JsonAlias("popup2Html")
    @Schema(description = "弹窗2 内容")
    private String popup2Content;

    @Schema(description = "弹窗3 是否弹出")
    private boolean popup3Enabled;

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
            case "lv1" -> lv1Task;
            case "lv2" -> lv2Task;
            case "lv3" -> lv3Task;
            case "lv4" -> lv4Task;
            case "s1" -> s1Task;
            case "s2" -> s2Task;
            case "s3" -> s3Task;
            case "s4" -> s4Task;
            default -> 0;
        };
    }
}
