-- ====================================================
-- 提现前置校验：每日完成指定任务组数
-- ====================================================

-- 1. 新增会员每日任务组完成统计表
CREATE TABLE IF NOT EXISTS `t_member_task_group_daily` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_id` BIGINT NOT NULL COMMENT '会员ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期，按业务自然日',
  `completed_groups` INT NOT NULL DEFAULT 0 COMMENT '当天完成任务组数',
  `create_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_date` (`member_id`, `stat_date`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员每日任务组完成统计表';

-- 2. 公共配置表新增字段
-- 注意：如果字段已存在会报错，生产环境请先检查
ALTER TABLE `t_public_config`
  ADD COLUMN `withdraw_daily_task_group_min` BIGINT DEFAULT 0 COMMENT '每日提现所需完成任务组数，0或空表示不限制';
