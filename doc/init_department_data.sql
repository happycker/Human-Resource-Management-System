-- ============================================
-- 部门数据初始化脚本
-- 数据库：MySQL/H2 (兼容模式)
-- 创建时间：2025-01-24
-- ============================================

-- 清空现有部门数据（可选，谨慎使用）
-- DELETE FROM `department` WHERE `deleted` = 0;

-- ============================================
-- 插入部门数据
-- ============================================

-- 1. 技术部
INSERT INTO `department` (
  `department_name`, 
  `department_code`, 
  `parent_id`, 
  `manager_id`, 
  `description`, 
  `sort_order`, 
  `status`, 
  `create_time`, 
  `update_time`, 
  `deleted`
) VALUES (
  '技术部',
  'TECH',
  0,
  NULL,
  '负责公司技术研发、系统维护和技术支持',
  1,
  1,
  NOW(),
  NOW(),
  0
);

-- 2. 人事部
INSERT INTO `department` (
  `department_name`, 
  `department_code`, 
  `parent_id`, 
  `manager_id`, 
  `description`, 
  `sort_order`, 
  `status`, 
  `create_time`, 
  `update_time`, 
  `deleted`
) VALUES (
  '人事部',
  'HR',
  0,
  NULL,
  '负责人力资源管理、招聘、培训和员工关系',
  2,
  1,
  NOW(),
  NOW(),
  0
);

-- 3. 财务部
INSERT INTO `department` (
  `department_name`, 
  `department_code`, 
  `parent_id`, 
  `manager_id`, 
  `description`, 
  `sort_order`, 
  `status`, 
  `create_time`, 
  `update_time`, 
  `deleted`
) VALUES (
  '财务部',
  'FINANCE',
  0,
  NULL,
  '负责公司财务管理、会计核算和资金管理',
  3,
  1,
  NOW(),
  NOW(),
  0
);

-- 4. 市场部
INSERT INTO `department` (
  `department_name`, 
  `department_code`, 
  `parent_id`, 
  `manager_id`, 
  `description`, 
  `sort_order`, 
  `status`, 
  `create_time`, 
  `update_time`, 
  `deleted`
) VALUES (
  '市场部',
  'MARKETING',
  0,
  NULL,
  '负责市场推广、品牌建设和营销活动',
  4,
  1,
  NOW(),
  NOW(),
  0
);

-- 5. 销售部
INSERT INTO `department` (
  `department_name`, 
  `department_code`, 
  `parent_id`, 
  `manager_id`, 
  `description`, 
  `sort_order`, 
  `status`, 
  `create_time`, 
  `update_time`, 
  `deleted`
) VALUES (
  '销售部',
  'SALES',
  0,
  NULL,
  '负责产品销售、客户维护和业务拓展',
  5,
  1,
  NOW(),
  NOW(),
  0
);

-- 6. 运营部
INSERT INTO `department` (
  `department_name`, 
  `department_code`, 
  `parent_id`, 
  `manager_id`, 
  `description`, 
  `sort_order`, 
  `status`, 
  `create_time`, 
  `update_time`, 
  `deleted`
) VALUES (
  '运营部',
  'OPERATIONS',
  0,
  NULL,
  '负责日常运营管理、流程优化和业务支持',
  6,
  1,
  NOW(),
  NOW(),
  0
);

-- 7. 行政部
INSERT INTO `department` (
  `department_name`, 
  `department_code`, 
  `parent_id`, 
  `manager_id`, 
  `description`, 
  `sort_order`, 
  `status`, 
  `create_time`, 
  `update_time`, 
  `deleted`
) VALUES (
  '行政部',
  'ADMIN',
  0,
  NULL,
  '负责行政事务、办公管理和后勤保障',
  7,
  1,
  NOW(),
  NOW(),
  0
);

-- 8. 产品部
INSERT INTO `department` (
  `department_name`, 
  `department_code`, 
  `parent_id`, 
  `manager_id`, 
  `description`, 
  `sort_order`, 
  `status`, 
  `create_time`, 
  `update_time`, 
  `deleted`
) VALUES (
  '产品部',
  'PRODUCT',
  0,
  NULL,
  '负责产品规划、设计和产品管理',
  8,
  1,
  NOW(),
  NOW(),
  0
);

-- ============================================
-- 子部门示例（可选）
-- ============================================

-- 注意：以下子部门的 parent_id 需要根据实际插入后的部门ID进行调整
-- 如果使用自增ID，建议先插入父部门，然后查询获取ID，再插入子部门

-- 示例：技术部下的子部门
-- 假设技术部的 department_id 为 1

-- 9. 前端开发组（技术部子部门）
-- INSERT INTO `department` (
--   `department_name`, 
--   `department_code`, 
--   `parent_id`, 
--   `manager_id`, 
--   `description`, 
--   `sort_order`, 
--   `status`, 
--   `create_time`, 
--   `update_time`, 
--   `deleted`
-- ) VALUES (
--   '前端开发组',
--   'TECH-FRONTEND',
--   1,  -- 父部门ID（技术部）
--   NULL,
--   '负责前端开发工作',
--   1,
--   1,
--   NOW(),
--   NOW(),
--   0
-- );

-- 10. 后端开发组（技术部子部门）
-- INSERT INTO `department` (
--   `department_name`, 
--   `department_code`, 
--   `parent_id`, 
--   `manager_id`, 
--   `description`, 
--   `sort_order`, 
--   `status`, 
--   `create_time`, 
--   `update_time`, 
--   `deleted`
-- ) VALUES (
--   '后端开发组',
--   'TECH-BACKEND',
--   1,  -- 父部门ID（技术部）
--   NULL,
--   '负责后端开发工作',
--   2,
--   1,
--   NOW(),
--   NOW(),
--   0
-- );

-- ============================================
-- 查询验证
-- ============================================

-- 查询所有启用的部门
-- SELECT 
--   `department_id`,
--   `department_name`,
--   `department_code`,
--   `parent_id`,
--   `status`,
--   `sort_order`
-- FROM `department`
-- WHERE `deleted` = 0 AND `status` = 1
-- ORDER BY `sort_order` ASC, `department_id` ASC;

-- ============================================
-- 使用说明
-- ============================================
-- 1. 执行此脚本前，请确保 department 表已创建
-- 2. 如果表中已有数据，建议先备份
-- 3. 部门编码（department_code）必须唯一
-- 4. parent_id = 0 表示顶级部门
-- 5. manager_id 可以为 NULL，后续可以通过更新操作关联部门经理
-- 6. 如果需要添加子部门，请先执行父部门的插入，获取 department_id 后，再插入子部门
-- 7. 建议按照 sort_order 排序显示部门列表
