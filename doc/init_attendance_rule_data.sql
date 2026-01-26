-- ============================================
-- 考勤规则数据初始化脚本
-- 数据库：MySQL/H2 (兼容模式)
-- 创建时间：2025-01-24
-- ============================================

-- 清空现有考勤规则数据（可选，谨慎使用）
-- DELETE FROM `attendance_rule`;

-- ============================================
-- 插入考勤规则数据
-- ============================================

-- 标准考勤规则（9:00-18:00）
INSERT INTO `attendance_rule` (
  `rule_name`,
  `work_start_time`,
  `work_end_time`,
  `late_threshold`,
  `early_threshold`,
  `is_flexible`,
  `flexible_hours`,
  `status`,
  `create_time`,
  `update_time`
) VALUES (
  '标准考勤规则',
  '09:00:00',
  '18:00:00',
  15,
  15,
  0,
  0,
  1,
  NOW(),
  NOW()
);

-- 弹性工作制规则（可选，示例）
-- INSERT INTO `attendance_rule` (
--   `rule_name`,
--   `work_start_time`,
--   `work_end_time`,
--   `late_threshold`,
--   `early_threshold`,
--   `is_flexible`,
--   `flexible_hours`,
--   `status`,
--   `create_time`,
--   `update_time`
-- ) VALUES (
--   '弹性工作制',
--   '09:00:00',
--   '18:00:00',
--   30,
--   30,
--   1,
--   1,
--   0,
--   NOW(),
--   NOW()
-- );

-- ============================================
-- 查询验证
-- ============================================

-- 查询所有启用的考勤规则
-- SELECT 
--   `rule_id`,
--   `rule_name`,
--   `work_start_time`,
--   `work_end_time`,
--   `late_threshold`,
--   `early_threshold`,
--   `status`
-- FROM `attendance_rule`
-- WHERE `status` = 1
-- ORDER BY `create_time` DESC;

-- ============================================
-- 使用说明
-- ============================================
-- 1. 执行此脚本前，请确保 attendance_rule 表已创建
-- 2. 如果表中已有数据，建议先备份
-- 3. 默认规则：上班时间 09:00，下班时间 18:00，迟到/早退阈值 15 分钟
-- 4. 系统会使用状态为启用（status=1）的规则，如果有多个启用的规则，使用最新创建的
-- 5. 建议只启用一个考勤规则
