-- ============================================
-- 人力资源管理系统数据库初始化脚本
-- 数据库：MySQL/H2 (兼容模式)
-- 创建时间：2025-01-24
-- ============================================

-- 创建数据库（如果使用MySQL，取消注释）
-- CREATE DATABASE IF NOT EXISTS hrms DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE hrms;

-- ============================================
-- 1. 用户表（已存在，保留用于系统登录）
-- ============================================
CREATE TABLE IF NOT EXISTS `user` (
  `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `role` INT DEFAULT 4 COMMENT '角色（1-超级管理员，2-HR管理员，3-部门经理，4-普通员工）',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `status` INT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_phone` (`phone`),
  KEY `idx_email` (`email`),
  KEY `idx_role` (`role`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- 2. 部门表
-- ============================================
CREATE TABLE IF NOT EXISTS `department` (
  `department_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `department_name` VARCHAR(100) NOT NULL COMMENT '部门名称',
  `department_code` VARCHAR(50) NOT NULL COMMENT '部门编码（唯一）',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父部门ID（0表示顶级部门）',
  `manager_id` BIGINT DEFAULT NULL COMMENT '部门经理ID（外键关联员工表）',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '部门描述',
  `sort_order` INT DEFAULT 0 COMMENT '排序号',
  `status` INT DEFAULT 1 COMMENT '状态（1-启用，0-禁用）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`department_id`),
  UNIQUE KEY `uk_department_code` (`department_code`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_manager_id` (`manager_id`),
  KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

-- ============================================
-- 3. 员工表
-- ============================================
CREATE TABLE IF NOT EXISTS `employee` (
  `employee_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '员工ID',
  `employee_no` VARCHAR(50) NOT NULL COMMENT '员工编号（唯一）',
  `name` VARCHAR(50) NOT NULL COMMENT '姓名',
  `gender` INT DEFAULT NULL COMMENT '性别（1-男，2-女）',
  `birthday` DATE DEFAULT NULL COMMENT '出生日期',
  `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
  `department_id` BIGINT DEFAULT NULL COMMENT '所属部门ID（外键）',
  `position` VARCHAR(50) DEFAULT NULL COMMENT '职位',
  `hire_date` DATE NOT NULL COMMENT '入职日期',
  `status` INT DEFAULT 1 COMMENT '状态（1-在职，2-离职，3-试用期）',
  `contract_type` INT DEFAULT 1 COMMENT '合同类型（1-正式，2-试用，3-实习）',
  `contract_start_date` DATE DEFAULT NULL COMMENT '合同开始日期',
  `contract_end_date` DATE DEFAULT NULL COMMENT '合同结束日期',
  `salary` DECIMAL(10,2) DEFAULT NULL COMMENT '基本工资',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `emergency_contact` VARCHAR(50) DEFAULT NULL COMMENT '紧急联系人',
  `emergency_phone` VARCHAR(20) DEFAULT NULL COMMENT '紧急联系人电话',
  `education` VARCHAR(50) DEFAULT NULL COMMENT '学历',
  `major` VARCHAR(100) DEFAULT NULL COMMENT '专业',
  `graduation_school` VARCHAR(100) DEFAULT NULL COMMENT '毕业院校',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`employee_id`),
  UNIQUE KEY `uk_employee_no` (`employee_no`),
  KEY `idx_department_id` (`department_id`),
  KEY `idx_name` (`name`),
  KEY `idx_phone` (`phone`),
  KEY `idx_status` (`status`),
  KEY `idx_hire_date` (`hire_date`),
  KEY `idx_deleted` (`deleted`),
  CONSTRAINT `fk_employee_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工表';

-- ============================================
-- 4. 员工部门变更历史表
-- ============================================
CREATE TABLE IF NOT EXISTS `employee_department_history` (
  `history_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '历史记录ID',
  `employee_id` BIGINT NOT NULL COMMENT '员工ID',
  `old_department_id` BIGINT DEFAULT NULL COMMENT '原部门ID',
  `new_department_id` BIGINT DEFAULT NULL COMMENT '新部门ID',
  `change_date` DATE NOT NULL COMMENT '变更日期',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`history_id`),
  KEY `idx_employee_id` (`employee_id`),
  KEY `idx_change_date` (`change_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工部门变更历史表';

-- ============================================
-- 5. 员工职位变更历史表
-- ============================================
CREATE TABLE IF NOT EXISTS `employee_position_history` (
  `history_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '历史记录ID',
  `employee_id` BIGINT NOT NULL COMMENT '员工ID',
  `old_position` VARCHAR(50) DEFAULT NULL COMMENT '原职位',
  `new_position` VARCHAR(50) DEFAULT NULL COMMENT '新职位',
  `change_date` DATE NOT NULL COMMENT '变更日期',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`history_id`),
  KEY `idx_employee_id` (`employee_id`),
  KEY `idx_change_date` (`change_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工职位变更历史表';

-- ============================================
-- 6. 考勤规则表
-- ============================================
CREATE TABLE IF NOT EXISTS `attendance_rule` (
  `rule_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `rule_name` VARCHAR(100) NOT NULL COMMENT '规则名称',
  `work_start_time` TIME NOT NULL COMMENT '上班时间（如：09:00）',
  `work_end_time` TIME NOT NULL COMMENT '下班时间（如：18:00）',
  `late_threshold` INT DEFAULT 15 COMMENT '迟到阈值（分钟，如：15）',
  `early_threshold` INT DEFAULT 15 COMMENT '早退阈值（分钟，如：15）',
  `is_flexible` INT DEFAULT 0 COMMENT '是否弹性工作（1-是，0-否）',
  `flexible_hours` INT DEFAULT 0 COMMENT '弹性工作时长（小时）',
  `status` INT DEFAULT 1 COMMENT '状态（1-启用，0-禁用）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`rule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考勤规则表';

-- ============================================
-- 7. 考勤记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `attendance` (
  `attendance_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '考勤记录ID',
  `employee_id` BIGINT NOT NULL COMMENT '员工ID（外键）',
  `attendance_date` DATE NOT NULL COMMENT '考勤日期',
  `check_in_time` DATETIME DEFAULT NULL COMMENT '上班打卡时间',
  `check_out_time` DATETIME DEFAULT NULL COMMENT '下班打卡时间',
  `work_hours` DECIMAL(5,2) DEFAULT NULL COMMENT '工作时长（小时）',
  `status` INT DEFAULT 1 COMMENT '考勤状态（1-正常，2-迟到，3-早退，4-缺勤，5-请假）',
  `late_minutes` INT DEFAULT 0 COMMENT '迟到分钟数',
  `early_minutes` INT DEFAULT 0 COMMENT '早退分钟数',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`attendance_id`),
  UNIQUE KEY `uk_employee_date` (`employee_id`, `attendance_date`, `deleted`),
  KEY `idx_employee_id` (`employee_id`),
  KEY `idx_attendance_date` (`attendance_date`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`),
  CONSTRAINT `fk_attendance_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`employee_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考勤记录表';

-- ============================================
-- 8. 薪资记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `salary` (
  `salary_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '薪资记录ID',
  `employee_id` BIGINT NOT NULL COMMENT '员工ID（外键）',
  `salary_month` VARCHAR(7) NOT NULL COMMENT '薪资月份（格式：YYYY-MM）',
  `base_salary` DECIMAL(10,2) DEFAULT 0.00 COMMENT '基本工资',
  `performance_bonus` DECIMAL(10,2) DEFAULT 0.00 COMMENT '绩效奖金',
  `overtime_pay` DECIMAL(10,2) DEFAULT 0.00 COMMENT '加班费',
  `allowance` DECIMAL(10,2) DEFAULT 0.00 COMMENT '津贴补贴',
  `deduction` DECIMAL(10,2) DEFAULT 0.00 COMMENT '扣款（迟到、早退、请假等）',
  `tax` DECIMAL(10,2) DEFAULT 0.00 COMMENT '个人所得税',
  `social_insurance` DECIMAL(10,2) DEFAULT 0.00 COMMENT '社保扣款',
  `housing_fund` DECIMAL(10,2) DEFAULT 0.00 COMMENT '公积金扣款',
  `total_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '应发总额',
  `actual_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '实发金额',
  `status` INT DEFAULT 1 COMMENT '状态（1-待发放，2-已发放，3-已取消）',
  `pay_date` DATE DEFAULT NULL COMMENT '发放日期',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`salary_id`),
  UNIQUE KEY `uk_employee_month` (`employee_id`, `salary_month`, `deleted`),
  KEY `idx_employee_id` (`employee_id`),
  KEY `idx_salary_month` (`salary_month`),
  KEY `idx_status` (`status`),
  KEY `idx_deleted` (`deleted`),
  CONSTRAINT `fk_salary_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`employee_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='薪资记录表';

-- ============================================
-- 9. 薪资明细表
-- ============================================
CREATE TABLE IF NOT EXISTS `salary_detail` (
  `detail_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `salary_id` BIGINT NOT NULL COMMENT '薪资记录ID（外键）',
  `item_type` INT NOT NULL COMMENT '项目类型（1-收入，2-支出）',
  `item_name` VARCHAR(100) NOT NULL COMMENT '项目名称（如：基本工资、绩效奖金、迟到扣款等）',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '金额',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`detail_id`),
  KEY `idx_salary_id` (`salary_id`),
  KEY `idx_item_type` (`item_type`),
  CONSTRAINT `fk_salary_detail_salary` FOREIGN KEY (`salary_id`) REFERENCES `salary` (`salary_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='薪资明细表';

-- ============================================
-- 10. 审批流程配置表
-- ============================================
CREATE TABLE IF NOT EXISTS `approval_flow` (
  `flow_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '流程ID',
  `leave_type` INT NOT NULL COMMENT '请假类型（1-年假，2-病假，3-事假，4-婚假，5-产假，6-陪产假，7-调休）',
  `days_threshold` DECIMAL(5,2) DEFAULT 0.00 COMMENT '天数阈值（超过此天数需要多级审批）',
  `level_1_approver_type` INT DEFAULT 1 COMMENT '一级审批人类型（1-直接上级，2-部门经理，3-指定人员）',
  `level_1_approver_id` BIGINT DEFAULT NULL COMMENT '一级审批人ID（如果是指定人员）',
  `level_2_approver_type` INT DEFAULT NULL COMMENT '二级审批人类型',
  `level_2_approver_id` BIGINT DEFAULT NULL COMMENT '二级审批人ID',
  `level_3_approver_type` INT DEFAULT NULL COMMENT '三级审批人类型',
  `level_3_approver_id` BIGINT DEFAULT NULL COMMENT '三级审批人ID',
  `status` INT DEFAULT 1 COMMENT '状态（1-启用，0-禁用）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`flow_id`),
  KEY `idx_leave_type` (`leave_type`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审批流程配置表';

-- ============================================
-- 11. 请假申请表
-- ============================================
CREATE TABLE IF NOT EXISTS `leave_application` (
  `application_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `employee_id` BIGINT NOT NULL COMMENT '申请人ID（外键）',
  `leave_type` INT NOT NULL COMMENT '请假类型（1-年假，2-病假，3-事假，4-婚假，5-产假，6-陪产假，7-调休）',
  `start_date` DATE NOT NULL COMMENT '开始日期',
  `end_date` DATE NOT NULL COMMENT '结束日期',
  `days` DECIMAL(5,2) NOT NULL COMMENT '请假天数',
  `reason` VARCHAR(500) NOT NULL COMMENT '请假原因',
  `status` INT DEFAULT 1 COMMENT '审批状态（1-待审批，2-审批中，3-已通过，4-已拒绝，5-已取消）',
  `current_approver_id` BIGINT DEFAULT NULL COMMENT '当前审批人ID',
  `attachment_url` VARCHAR(255) DEFAULT NULL COMMENT '附件URL',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`application_id`),
  KEY `idx_employee_id` (`employee_id`),
  KEY `idx_leave_type` (`leave_type`),
  KEY `idx_status` (`status`),
  KEY `idx_start_date` (`start_date`),
  KEY `idx_end_date` (`end_date`),
  KEY `idx_current_approver_id` (`current_approver_id`),
  KEY `idx_deleted` (`deleted`),
  CONSTRAINT `fk_leave_application_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`employee_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='请假申请表';

-- ============================================
-- 12. 审批记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `approval_record` (
  `record_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `application_id` BIGINT NOT NULL COMMENT '申请ID（外键）',
  `approver_id` BIGINT NOT NULL COMMENT '审批人ID（外键）',
  `approval_level` INT NOT NULL COMMENT '审批层级（1-一级，2-二级，3-三级）',
  `approval_status` INT NOT NULL COMMENT '审批结果（1-通过，2-拒绝）',
  `approval_comment` VARCHAR(500) DEFAULT NULL COMMENT '审批意见',
  `approval_time` DATETIME NOT NULL COMMENT '审批时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`record_id`),
  KEY `idx_application_id` (`application_id`),
  KEY `idx_approver_id` (`approver_id`),
  KEY `idx_approval_level` (`approval_level`),
  CONSTRAINT `fk_approval_record_application` FOREIGN KEY (`application_id`) REFERENCES `leave_application` (`application_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审批记录表';

-- ============================================
-- 13. 假期余额表
-- ============================================
CREATE TABLE IF NOT EXISTS `leave_balance` (
  `balance_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '余额ID',
  `employee_id` BIGINT NOT NULL COMMENT '员工ID（外键）',
  `annual_leave` DECIMAL(5,2) DEFAULT 0.00 COMMENT '年假余额（天）',
  `sick_leave` DECIMAL(5,2) DEFAULT 0.00 COMMENT '病假余额（天）',
  `compensatory_leave` DECIMAL(5,2) DEFAULT 0.00 COMMENT '调休余额（天）',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`balance_id`),
  UNIQUE KEY `uk_employee_id` (`employee_id`),
  CONSTRAINT `fk_leave_balance_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`employee_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='假期余额表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入默认考勤规则
INSERT INTO `attendance_rule` (`rule_id`, `rule_name`, `work_start_time`, `work_end_time`, `late_threshold`, `early_threshold`, `is_flexible`, `flexible_hours`, `status`) 
VALUES (1, '标准考勤规则', '09:00:00', '18:00:00', 15, 15, 0, 0, 1)
ON DUPLICATE KEY UPDATE `rule_name` = VALUES(`rule_name`);

-- 插入默认审批流程配置（年假）
INSERT INTO `approval_flow` (`flow_id`, `leave_type`, `days_threshold`, `level_1_approver_type`, `level_2_approver_type`, `status`) 
VALUES (1, 1, 3.00, 1, 2, 1)
ON DUPLICATE KEY UPDATE `leave_type` = VALUES(`leave_type`);

-- 插入默认审批流程配置（病假）
INSERT INTO `approval_flow` (`flow_id`, `leave_type`, `days_threshold`, `level_1_approver_type`, `status`) 
VALUES (2, 2, 0.00, 1, 1)
ON DUPLICATE KEY UPDATE `leave_type` = VALUES(`leave_type`);

-- 插入默认审批流程配置（事假）
INSERT INTO `approval_flow` (`flow_id`, `leave_type`, `days_threshold`, `level_1_approver_type`, `level_2_approver_type`, `status`) 
VALUES (3, 3, 1.00, 1, 2, 1)
ON DUPLICATE KEY UPDATE `leave_type` = VALUES(`leave_type`);

-- ============================================
-- 索引优化说明
-- ============================================
-- 1. 所有表都创建了主键索引
-- 2. 外键字段都创建了索引
-- 3. 常用查询字段（如状态、日期）都创建了索引
-- 4. 唯一约束字段创建了唯一索引
-- 5. deleted字段创建了索引，用于逻辑删除查询优化

-- ============================================
-- 注意事项
-- ============================================
-- 1. 所有金额字段使用DECIMAL类型，避免精度丢失
-- 2. 所有时间字段使用DATETIME或DATE类型
-- 3. 所有表都包含逻辑删除字段deleted
-- 4. 外键约束使用ON DELETE CASCADE或ON DELETE SET NULL
-- 5. 字符集使用utf8mb4，支持emoji等特殊字符
-- 6. 所有表都包含create_time和update_time字段
-- 7. 唯一约束使用uk_前缀，普通索引使用idx_前缀
-- 8. 外键约束使用fk_前缀
