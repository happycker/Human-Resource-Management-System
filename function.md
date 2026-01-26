# 人力资源管理系统功能需求文档

## 一、系统概述

本系统是一个前后端分离的PC端人力资源管理系统，采用以下技术栈：
- **后端**：Spring Boot + MyBatis + JPA + JWT
- **前端**：Vue 3 + Element Plus + Pinia + Vue Router

## 二、系统角色

系统需要支持以下角色：
1. **超级管理员**：拥有所有权限，可以管理所有模块
2. **HR管理员**：可以管理员工档案、部门、考勤、薪资、审批流程
3. **部门经理**：可以查看本部门员工信息、审批请假申请
4. **普通员工**：可以查看个人信息、打卡、申请请假、查看薪资记录

## 三、功能模块详细设计

### 3.1 员工档案管理

#### 3.1.1 功能描述
管理公司所有员工的基本信息、工作信息、合同信息等。

#### 3.1.2 数据模型设计

**员工表（employee）**
- `employee_id` (Long, 主键)：员工ID
- `employee_no` (String)：员工编号（唯一）
- `name` (String)：姓名
- `gender` (Integer)：性别（1-男，2-女）
- `birthday` (LocalDate)：出生日期
- `id_card` (String)：身份证号
- `phone` (String)：手机号
- `email` (String)：邮箱
- `address` (String)：地址
- `department_id` (Long)：所属部门ID（外键）
- `position` (String)：职位
- `hire_date` (LocalDate)：入职日期
- `status` (Integer)：状态（1-在职，2-离职，3-试用期）
- `contract_type` (Integer)：合同类型（1-正式，2-试用，3-实习）
- `contract_start_date` (LocalDate)：合同开始日期
- `contract_end_date` (LocalDate)：合同结束日期
- `salary` (BigDecimal)：基本工资
- `avatar` (String)：头像URL
- `emergency_contact` (String)：紧急联系人
- `emergency_phone` (String)：紧急联系人电话
- `education` (String)：学历
- `major` (String)：专业
- `graduation_school` (String)：毕业院校
- `create_time` (LocalDateTime)：创建时间
- `update_time` (LocalDateTime)：更新时间
- `deleted` (Integer)：逻辑删除（0-未删除，1-已删除）

#### 3.1.3 功能点
1. **员工列表查询**
   - 支持分页查询
   - 支持按部门、状态、姓名、员工编号筛选
   - 支持按入职日期、创建时间排序

2. **员工信息新增**
   - 必填项：姓名、员工编号、部门、职位、入职日期
   - 员工编号自动生成或手动输入（需唯一性校验）
   - 支持上传头像

3. **员工信息编辑**
   - 可修改员工所有信息
   - 修改部门时需记录变更历史
   - 修改职位时需记录变更历史

4. **员工信息删除**
   - 逻辑删除，不物理删除
   - 删除前需校验是否有未完成的审批流程

5. **员工详情查看**
   - 查看员工完整信息
   - 查看员工部门变更历史
   - 查看员工职位变更历史
   - 查看员工考勤统计
   - 查看员工薪资记录

6. **员工信息导出**
   - 支持导出Excel格式
   - 可自定义导出字段

#### 3.1.4 权限控制
- 所有角色可查看员工列表（但普通员工只能查看自己的信息）
- HR管理员和超级管理员可新增、编辑、删除员工
- 部门经理可查看本部门员工信息

---

### 3.2 部门架构管理

#### 3.2.1 功能描述
管理公司的组织架构，支持多级部门结构。

#### 3.2.2 数据模型设计

**部门表（department）**
- `department_id` (Long, 主键)：部门ID
- `department_name` (String)：部门名称
- `department_code` (String)：部门编码（唯一）
- `parent_id` (Long)：父部门ID（0表示顶级部门）
- `manager_id` (Long)：部门经理ID（外键关联员工表）
- `description` (String)：部门描述
- `sort_order` (Integer)：排序号
- `status` (Integer)：状态（1-启用，0-禁用）
- `create_time` (LocalDateTime)：创建时间
- `update_time` (LocalDateTime)：更新时间
- `deleted` (Integer)：逻辑删除（0-未删除，1-已删除）

#### 3.2.3 功能点
1. **部门树形结构展示**
   - 以树形结构展示所有部门
   - 支持展开/折叠
   - 显示部门人数统计

2. **部门新增**
   - 必填项：部门名称、部门编码
   - 选择父部门（支持多级）
   - 选择部门经理（可选）
   - 部门编码需唯一性校验

3. **部门编辑**
   - 可修改部门信息
   - 修改父部门时需校验是否会造成循环引用
   - 修改部门经理时需记录变更历史

4. **部门删除**
   - 删除前需校验：
     - 是否有子部门
     - 是否有员工
   - 逻辑删除

5. **部门详情查看**
   - 查看部门基本信息
   - 查看部门员工列表
   - 查看部门经理信息
   - 查看子部门列表

6. **部门人员统计**
   - 统计各部门人数
   - 支持按部门层级统计

#### 3.2.4 权限控制
- 所有角色可查看部门架构
- HR管理员和超级管理员可新增、编辑、删除部门
- 部门经理可查看本部门及子部门信息

---

### 3.3 考勤打卡记录

#### 3.3.1 功能描述
记录员工每日的上下班打卡时间，支持考勤统计和异常处理。

#### 3.3.2 数据模型设计

**考勤记录表（attendance）**
- `attendance_id` (Long, 主键)：考勤记录ID
- `employee_id` (Long)：员工ID（外键）
- `attendance_date` (LocalDate)：考勤日期
- `check_in_time` (LocalDateTime)：上班打卡时间
- `check_out_time` (LocalDateTime)：下班打卡时间
- `work_hours` (BigDecimal)：工作时长（小时）
- `status` (Integer)：考勤状态（1-正常，2-迟到，3-早退，4-缺勤，5-请假）
- `late_minutes` (Integer)：迟到分钟数
- `early_minutes` (Integer)：早退分钟数
- `remark` (String)：备注
- `create_time` (LocalDateTime)：创建时间
- `update_time` (LocalDateTime)：更新时间
- `deleted` (Integer)：逻辑删除（0-未删除，1-已删除）

**考勤规则表（attendance_rule）**
- `rule_id` (Long, 主键)：规则ID
- `rule_name` (String)：规则名称
- `work_start_time` (LocalTime)：上班时间（如：09:00）
- `work_end_time` (LocalTime)：下班时间（如：18:00）
- `late_threshold` (Integer)：迟到阈值（分钟，如：15）
- `early_threshold` (Integer)：早退阈值（分钟，如：15）
- `is_flexible` (Integer)：是否弹性工作（1-是，0-否）
- `flexible_hours` (Integer)：弹性工作时长（小时）
- `status` (Integer)：状态（1-启用，0-禁用）
- `create_time` (LocalDateTime)：创建时间
- `update_time` (LocalDateTime)：更新时间

#### 3.3.3 功能点
1. **打卡功能**
   - 员工可进行上班打卡和下班打卡
   - 支持定位打卡（可选）
   - 一天只能打一次上班卡和一次下班卡
   - 打卡时间自动记录

2. **考勤记录查询**
   - 支持按员工、日期范围查询
   - 支持按考勤状态筛选
   - 支持分页查询
   - 显示考勤统计（正常天数、迟到次数、早退次数、缺勤天数）

3. **考勤记录补录**
   - HR管理员可手动补录考勤记录
   - 需填写补录原因
   - 记录补录操作人

4. **考勤异常处理**
   - 自动识别迟到、早退、缺勤
   - 支持手动调整考勤状态
   - 支持添加备注说明

5. **考勤统计报表**
   - 按月统计员工考勤情况
   - 统计正常出勤天数、迟到次数、早退次数、缺勤天数
   - 支持导出Excel报表

6. **考勤规则配置**
   - 配置上下班时间
   - 配置迟到、早退阈值
   - 支持弹性工作时间配置

#### 3.3.4 权限控制
- 所有员工可进行打卡操作
- 所有员工可查看自己的考勤记录
- HR管理员和超级管理员可查看所有员工考勤记录
- HR管理员和超级管理员可补录、修改考勤记录
- 部门经理可查看本部门员工考勤记录

---

### 3.4 薪资发放记录

#### 3.4.1 功能描述
记录员工每月的薪资发放情况，包括基本工资、绩效、奖金、扣款等。

#### 3.4.2 数据模型设计

**薪资记录表（salary）**
- `salary_id` (Long, 主键)：薪资记录ID
- `employee_id` (Long)：员工ID（外键）
- `salary_month` (String)：薪资月份（格式：YYYY-MM）
- `base_salary` (BigDecimal)：基本工资
- `performance_bonus` (BigDecimal)：绩效奖金
- `overtime_pay` (BigDecimal)：加班费
- `allowance` (BigDecimal)：津贴补贴
- `deduction` (BigDecimal)：扣款（迟到、早退、请假等）
- `tax` (BigDecimal)：个人所得税
- `social_insurance` (BigDecimal)：社保扣款
- `housing_fund` (BigDecimal)：公积金扣款
- `total_amount` (BigDecimal)：应发总额
- `actual_amount` (BigDecimal)：实发金额
- `status` (Integer)：状态（1-待发放，2-已发放，3-已取消）
- `pay_date` (LocalDate)：发放日期
- `remark` (String)：备注
- `create_time` (LocalDateTime)：创建时间
- `update_time` (LocalDateTime)：更新时间
- `deleted` (Integer)：逻辑删除（0-未删除，1-已删除）

**薪资明细表（salary_detail）**
- `detail_id` (Long, 主键)：明细ID
- `salary_id` (Long)：薪资记录ID（外键）
- `item_type` (Integer)：项目类型（1-收入，2-支出）
- `item_name` (String)：项目名称（如：基本工资、绩效奖金、迟到扣款等）
- `amount` (BigDecimal)：金额
- `create_time` (LocalDateTime)：创建时间

#### 3.4.3 功能点
1. **薪资记录查询**
   - 支持按员工、月份查询
   - 支持按状态筛选
   - 支持分页查询
   - 显示薪资统计信息

2. **薪资计算与生成**
   - 支持按月批量生成薪资记录
   - 自动计算：
     - 基本工资（从员工档案获取）
     - 绩效奖金（需手动输入或从绩效系统获取）
     - 加班费（根据考勤记录计算）
     - 扣款（根据考勤异常、请假等计算）
     - 社保、公积金（根据规则计算）
     - 个人所得税（根据税率计算）
   - 生成薪资明细

3. **薪资记录编辑**
   - HR管理员可手动调整各项金额
   - 记录调整原因
   - 记录操作人

4. **薪资发放**
   - 标记薪资为已发放
   - 记录发放日期
   - 支持批量发放

5. **薪资明细查看**
   - 查看薪资详细组成
   - 支持导出薪资条（PDF/Excel）

6. **薪资统计报表**
   - 按部门统计薪资总额
   - 按月统计薪资趋势
   - 支持导出统计报表

#### 3.4.4 权限控制
- 员工只能查看自己的薪资记录
- HR管理员和超级管理员可查看、编辑、生成所有薪资记录
- 部门经理可查看本部门员工薪资统计（不显示具体金额，只显示统计信息）

---

### 3.5 请假审批流

#### 3.5.1 功能描述
员工提交请假申请，经过审批流程后生效，支持多种请假类型和多级审批。

#### 3.5.2 数据模型设计

**请假申请表（leave_application）**
- `application_id` (Long, 主键)：申请ID
- `employee_id` (Long)：申请人ID（外键）
- `leave_type` (Integer)：请假类型（1-年假，2-病假，3-事假，4-婚假，5-产假，6-陪产假，7-调休）
- `start_date` (LocalDate)：开始日期
- `end_date` (LocalDate)：结束日期
- `days` (BigDecimal)：请假天数
- `reason` (String)：请假原因
- `status` (Integer)：审批状态（1-待审批，2-审批中，3-已通过，4-已拒绝，5-已取消）
- `current_approver_id` (Long)：当前审批人ID
- `create_time` (LocalDateTime)：申请时间
- `update_time` (LocalDateTime)：更新时间
- `deleted` (Integer)：逻辑删除（0-未删除，1-已删除）

**审批记录表（approval_record）**
- `record_id` (Long, 主键)：记录ID
- `application_id` (Long)：申请ID（外键）
- `approver_id` (Long)：审批人ID（外键）
- `approval_level` (Integer)：审批层级（1-一级，2-二级，3-三级）
- `approval_status` (Integer)：审批结果（1-通过，2-拒绝）
- `approval_comment` (String)：审批意见
- `approval_time` (LocalDateTime)：审批时间
- `create_time` (LocalDateTime)：创建时间

**审批流程配置表（approval_flow）**
- `flow_id` (Long, 主键)：流程ID
- `leave_type` (Integer)：请假类型
- `days_threshold` (BigDecimal)：天数阈值（超过此天数需要多级审批）
- `level_1_approver_type` (Integer)：一级审批人类型（1-直接上级，2-部门经理，3-指定人员）
- `level_1_approver_id` (Long)：一级审批人ID（如果是指定人员）
- `level_2_approver_type` (Integer)：二级审批人类型
- `level_2_approver_id` (Long)：二级审批人ID
- `level_3_approver_type` (Integer)：三级审批人类型
- `level_3_approver_id` (Long)：三级审批人ID
- `status` (Integer)：状态（1-启用，0-禁用）
- `create_time` (LocalDateTime)：创建时间
- `update_time` (LocalDateTime)：更新时间

#### 3.5.3 功能点
1. **请假申请提交**
   - 员工填写请假信息：
     - 选择请假类型
     - 选择开始日期和结束日期
     - 自动计算请假天数（排除周末，可选排除节假日）
     - 填写请假原因
   - 提交后进入审批流程
   - 支持上传附件（如病假证明）

2. **请假申请查询**
   - 员工可查看自己的请假申请列表
   - 支持按状态、类型、日期范围筛选
   - 显示审批进度

3. **请假审批**
   - 审批人可查看待审批的请假申请
   - 支持通过/拒绝操作
   - 可填写审批意见
   - 多级审批流程：
     - 根据请假类型和天数确定审批流程
     - 一级审批通过后进入下一级
     - 任何一级拒绝则流程结束
   - 审批通过后自动更新员工假期余额（如年假）

4. **请假申请撤销**
   - 员工可撤销待审批或审批中的申请
   - 已通过或已拒绝的申请不可撤销

5. **审批流程配置**
   - HR管理员可配置不同请假类型的审批流程
   - 支持按请假天数设置不同的审批流程
   - 支持指定审批人或按角色自动分配

6. **请假统计**
   - 统计员工请假情况
   - 统计各部门请假情况
   - 支持导出请假报表

7. **假期余额管理**
   - 管理员工年假、调休等假期余额
   - 请假审批通过后自动扣减
   - 支持手动调整余额

#### 3.5.4 权限控制
- 所有员工可提交请假申请
- 所有员工可查看自己的请假申请
- 审批人可查看和审批分配给自己的申请
- HR管理员和超级管理员可查看所有请假申请
- HR管理员和超级管理员可配置审批流程
- 部门经理可查看本部门员工的请假申请

---

## 四、通用功能

### 4.1 用户认证与授权
- JWT Token认证
- 基于角色的权限控制（RBAC）
- 接口权限拦截

### 4.2 数据字典
- 系统配置项管理
- 枚举值统一管理

### 4.3 操作日志
- 记录关键操作日志
- 支持操作日志查询

### 4.4 文件上传
- 支持头像上传
- 支持附件上传（请假证明等）

### 4.5 数据导出
- 支持Excel导出
- 支持PDF导出（薪资条）

---

## 五、数据库设计原则

1. **统一字段**：所有表都包含 `create_time`、`update_time`、`deleted` 字段
2. **逻辑删除**：使用 `deleted` 字段进行逻辑删除，不物理删除数据
3. **外键关联**：使用外键关联相关表，保证数据完整性
4. **索引优化**：在常用查询字段上建立索引

---

## 六、接口设计规范

### 6.1 统一响应格式
```json
{
  "status": 0,
  "msg": "success",
  "data": {}
}
```

### 6.2 分页响应格式
```json
{
  "status": 0,
  "msg": "success",
  "data": {
    "total": 100,
    "list": []
  }
}
```

### 6.3 接口命名规范
- 查询列表：`GET /admin/{module}/page`
- 查询详情：`GET /admin/{module}/detail`
- 新增：`POST /admin/{module}/add`
- 更新：`POST /admin/{module}/update`
- 删除：`GET /admin/{module}/delete`

---

## 七、API接口汇总

### 7.1 用户认证接口

#### 7.1.1 登录
- **接口地址**：`POST /api/auth/login`
- **接口说明**：用户登录
- **请求参数**：
  ```json
  {
    "username": "string",
    "password": "string"
  }
  ```
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": "token字符串"
  }
  ```

#### 7.1.2 注册
- **接口地址**：`POST /api/auth/register`
- **接口说明**：用户注册
- **请求参数**：
  ```json
  {
    "username": "string",
    "password": "string",
    "realName": "string",
    "phone": "string",
    "email": "string"
  }
  ```
- **响应数据**：标准响应格式

#### 7.1.3 获取当前用户信息
- **接口地址**：`GET /admin/user-info/current`
- **接口说明**：获取当前登录用户信息
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": {
      "userId": 1,
      "username": "string",
      "realName": "string",
      "role": 1
    }
  }
  ```

---

### 7.2 员工档案管理接口

#### 7.2.1 员工列表查询（分页）
- **接口地址**：`GET /admin/employee/page`
- **接口说明**：分页查询员工列表
- **请求参数**：
  - `page` (Integer, 必填)：页码
  - `size` (Integer, 必填)：每页数量
  - `departmentId` (Long, 可选)：部门ID
  - `status` (Integer, 可选)：状态（1-在职，2-离职，3-试用期）
  - `name` (String, 可选)：姓名（模糊查询）
  - `employeeNo` (String, 可选)：员工编号（模糊查询）
- **响应数据**：分页响应格式

#### 7.2.2 员工详情查询
- **接口地址**：`GET /admin/employee/detail`
- **接口说明**：根据ID查询员工详情
- **请求参数**：
  - `id` (Long, 必填)：员工ID
- **响应数据**：标准响应格式，data为员工对象

#### 7.2.3 新增员工
- **接口地址**：`POST /admin/employee/add`
- **接口说明**：新增员工信息
- **请求参数**：员工对象（JSON）
- **响应数据**：标准响应格式

#### 7.2.4 更新员工信息
- **接口地址**：`POST /admin/employee/update`
- **接口说明**：更新员工信息
- **请求参数**：员工对象（JSON，必须包含employeeId）
- **响应数据**：标准响应格式

#### 7.2.5 删除员工
- **接口地址**：`GET /admin/employee/delete`
- **接口说明**：逻辑删除员工
- **请求参数**：
  - `id` (Long, 必填)：员工ID
- **响应数据**：标准响应格式

#### 7.2.6 员工信息导出
- **接口地址**：`GET /admin/employee/export`
- **接口说明**：导出员工信息Excel
- **请求参数**：
  - `departmentId` (Long, 可选)：部门ID
  - `status` (Integer, 可选)：状态
- **响应数据**：Excel文件流

#### 7.2.7 员工编号唯一性校验
- **接口地址**：`GET /admin/employee/check-employee-no`
- **接口说明**：校验员工编号是否已存在
- **请求参数**：
  - `employeeNo` (String, 必填)：员工编号
  - `employeeId` (Long, 可选)：员工ID（更新时传入，排除自己）
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": {
      "exists": false
    }
  }
  ```

#### 7.2.8 上传员工头像
- **接口地址**：`POST /admin/employee/upload-avatar`
- **接口说明**：上传员工头像
- **请求参数**：multipart/form-data，文件字段名为 `file`
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": {
      "url": "头像URL"
    }
  }
  ```

---

### 7.3 部门架构管理接口

#### 7.3.1 部门树形结构查询
- **接口地址**：`GET /admin/department/tree`
- **接口说明**：获取部门树形结构
- **请求参数**：无
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": [
      {
        "departmentId": 1,
        "departmentName": "技术部",
        "departmentCode": "TECH",
        "parentId": 0,
        "managerId": 1,
        "children": [],
        "employeeCount": 10
      }
    ]
  }
  ```

#### 7.3.2 部门列表查询（分页）
- **接口地址**：`GET /admin/department/page`
- **接口说明**：分页查询部门列表
- **请求参数**：
  - `page` (Integer, 必填)：页码
  - `size` (Integer, 必填)：每页数量
  - `parentId` (Long, 可选)：父部门ID
  - `status` (Integer, 可选)：状态（1-启用，0-禁用）
- **响应数据**：分页响应格式

#### 7.3.3 部门详情查询
- **接口地址**：`GET /admin/department/detail`
- **接口说明**：根据ID查询部门详情
- **请求参数**：
  - `id` (Long, 必填)：部门ID
- **响应数据**：标准响应格式，data为部门对象

#### 7.3.4 新增部门
- **接口地址**：`POST /admin/department/add`
- **接口说明**：新增部门
- **请求参数**：部门对象（JSON）
- **响应数据**：标准响应格式

#### 7.3.5 更新部门信息
- **接口地址**：`POST /admin/department/update`
- **接口说明**：更新部门信息
- **请求参数**：部门对象（JSON，必须包含departmentId）
- **响应数据**：标准响应格式

#### 7.3.6 删除部门
- **接口地址**：`GET /admin/department/delete`
- **接口说明**：逻辑删除部门
- **请求参数**：
  - `id` (Long, 必填)：部门ID
- **响应数据**：标准响应格式

#### 7.3.7 部门编码唯一性校验
- **接口地址**：`GET /admin/department/check-code`
- **接口说明**：校验部门编码是否已存在
- **请求参数**：
  - `departmentCode` (String, 必填)：部门编码
  - `departmentId` (Long, 可选)：部门ID（更新时传入）
- **响应数据**：标准响应格式，data包含exists字段

#### 7.3.8 获取部门员工列表
- **接口地址**：`GET /admin/department/employees`
- **接口说明**：获取指定部门的员工列表
- **请求参数**：
  - `departmentId` (Long, 必填)：部门ID
  - `includeChildren` (Boolean, 可选)：是否包含子部门员工，默认false
- **响应数据**：标准响应格式，data为员工列表

#### 7.3.9 部门人员统计
- **接口地址**：`GET /admin/department/statistics`
- **接口说明**：统计各部门人员数量
- **请求参数**：无
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": [
      {
        "departmentId": 1,
        "departmentName": "技术部",
        "employeeCount": 10
      }
    ]
  }
  ```

---

### 7.4 考勤打卡记录接口

#### 7.4.1 上班打卡
- **接口地址**：`POST /admin/attendance/check-in`
- **接口说明**：员工上班打卡
- **请求参数**：
  ```json
  {
    "employeeId": 1,
    "latitude": 39.9,
    "longitude": 116.4
  }
  ```
  - `latitude`、`longitude` 为可选参数（定位打卡）
- **响应数据**：标准响应格式

#### 7.4.2 下班打卡
- **接口地址**：`POST /admin/attendance/check-out`
- **接口说明**：员工下班打卡
- **请求参数**：同上班打卡
- **响应数据**：标准响应格式

#### 7.4.3 获取今日打卡状态
- **接口地址**：`GET /admin/attendance/today-status`
- **接口说明**：获取当前员工今日打卡状态
- **请求参数**：
  - `employeeId` (Long, 必填)：员工ID
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": {
      "checkInTime": "2025-01-24 09:00:00",
      "checkOutTime": null,
      "canCheckIn": false,
      "canCheckOut": true
    }
  }
  ```

#### 7.4.4 考勤记录查询（分页）
- **接口地址**：`GET /admin/attendance/page`
- **接口说明**：分页查询考勤记录
- **请求参数**：
  - `page` (Integer, 必填)：页码
  - `size` (Integer, 必填)：每页数量
  - `employeeId` (Long, 可选)：员工ID
  - `startDate` (String, 可选)：开始日期（格式：yyyy-MM-dd）
  - `endDate` (String, 可选)：结束日期（格式：yyyy-MM-dd）
  - `status` (Integer, 可选)：考勤状态（1-正常，2-迟到，3-早退，4-缺勤，5-请假）
- **响应数据**：分页响应格式

#### 7.4.5 考勤记录详情
- **接口地址**：`GET /admin/attendance/detail`
- **接口说明**：查询考勤记录详情
- **请求参数**：
  - `id` (Long, 必填)：考勤记录ID
- **响应数据**：标准响应格式

#### 7.4.6 补录考勤记录
- **接口地址**：`POST /admin/attendance/supplement`
- **接口说明**：HR管理员手动补录考勤记录
- **请求参数**：
  ```json
  {
    "employeeId": 1,
    "attendanceDate": "2025-01-24",
    "checkInTime": "2025-01-24 09:00:00",
    "checkOutTime": "2025-01-24 18:00:00",
    "remark": "补录原因"
  }
  ```
- **响应数据**：标准响应格式

#### 7.4.7 更新考勤记录
- **接口地址**：`POST /admin/attendance/update`
- **接口说明**：更新考勤记录（HR管理员）
- **请求参数**：考勤记录对象（JSON，必须包含attendanceId）
- **响应数据**：标准响应格式

#### 7.4.8 考勤统计
- **接口地址**：`GET /admin/attendance/statistics`
- **接口说明**：统计员工考勤情况
- **请求参数**：
  - `employeeId` (Long, 必填)：员工ID
  - `month` (String, 必填)：月份（格式：yyyy-MM）
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": {
      "normalDays": 20,
      "lateCount": 2,
      "earlyCount": 1,
      "absentDays": 0,
      "leaveDays": 2
    }
  }
  ```

#### 7.4.9 考勤统计报表导出
- **接口地址**：`GET /admin/attendance/export-statistics`
- **接口说明**：导出考勤统计Excel
- **请求参数**：
  - `employeeId` (Long, 可选)：员工ID
  - `startDate` (String, 可选)：开始日期
  - `endDate` (String, 可选)：结束日期
- **响应数据**：Excel文件流

#### 7.4.10 考勤规则配置查询
- **接口地址**：`GET /admin/attendance-rule/detail`
- **接口说明**：查询考勤规则配置
- **请求参数**：无
- **响应数据**：标准响应格式，data为考勤规则对象

#### 7.4.11 更新考勤规则配置
- **接口地址**：`POST /admin/attendance-rule/update`
- **接口说明**：更新考勤规则配置
- **请求参数**：考勤规则对象（JSON）
- **响应数据**：标准响应格式

---

### 7.5 薪资发放记录接口

#### 7.5.1 薪资记录查询（分页）
- **接口地址**：`GET /admin/salary/page`
- **接口说明**：分页查询薪资记录
- **请求参数**：
  - `page` (Integer, 必填)：页码
  - `size` (Integer, 必填)：每页数量
  - `employeeId` (Long, 可选)：员工ID
  - `salaryMonth` (String, 可选)：薪资月份（格式：yyyy-MM）
  - `status` (Integer, 可选)：状态（1-待发放，2-已发放，3-已取消）
- **响应数据**：分页响应格式

#### 7.5.2 薪资记录详情
- **接口地址**：`GET /admin/salary/detail`
- **接口说明**：查询薪资记录详情
- **请求参数**：
  - `id` (Long, 必填)：薪资记录ID
- **响应数据**：标准响应格式，data为薪资记录对象（包含明细）

#### 7.5.3 生成薪资记录
- **接口地址**：`POST /admin/salary/generate`
- **接口说明**：批量生成指定月份的薪资记录
- **请求参数**：
  ```json
  {
    "salaryMonth": "2025-01",
    "employeeIds": [1, 2, 3]
  }
  ```
  - `employeeIds` 为空时，为所有在职员工生成
- **响应数据**：标准响应格式

#### 7.5.4 新增薪资记录
- **接口地址**：`POST /admin/salary/add`
- **接口说明**：手动新增薪资记录
- **请求参数**：薪资记录对象（JSON）
- **响应数据**：标准响应格式

#### 7.5.5 更新薪资记录
- **接口地址**：`POST /admin/salary/update`
- **接口说明**：更新薪资记录
- **请求参数**：薪资记录对象（JSON，必须包含salaryId）
- **响应数据**：标准响应格式

#### 7.5.6 删除薪资记录
- **接口地址**：`GET /admin/salary/delete`
- **接口说明**：逻辑删除薪资记录
- **请求参数**：
  - `id` (Long, 必填)：薪资记录ID
- **响应数据**：标准响应格式

#### 7.5.7 薪资发放
- **接口地址**：`POST /admin/salary/pay`
- **接口说明**：标记薪资为已发放
- **请求参数**：
  ```json
  {
    "salaryIds": [1, 2, 3],
    "payDate": "2025-01-25"
  }
  ```
- **响应数据**：标准响应格式

#### 7.5.8 批量发放薪资
- **接口地址**：`POST /admin/salary/batch-pay`
- **接口说明**：批量标记薪资为已发放
- **请求参数**：同薪资发放
- **响应数据**：标准响应格式

#### 7.5.9 薪资明细查询
- **接口地址**：`GET /admin/salary/detail-list`
- **接口说明**：查询薪资明细列表
- **请求参数**：
  - `salaryId` (Long, 必填)：薪资记录ID
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": [
      {
        "itemName": "基本工资",
        "itemType": 1,
        "amount": 10000
      }
    ]
  }
  ```

#### 7.5.10 导出薪资条
- **接口地址**：`GET /admin/salary/export-slip`
- **接口说明**：导出薪资条（PDF/Excel）
- **请求参数**：
  - `id` (Long, 必填)：薪资记录ID
  - `format` (String, 可选)：格式（pdf/excel），默认excel
- **响应数据**：文件流

#### 7.5.11 薪资统计
- **接口地址**：`GET /admin/salary/statistics`
- **接口说明**：统计薪资信息
- **请求参数**：
  - `departmentId` (Long, 可选)：部门ID
  - `startMonth` (String, 可选)：开始月份
  - `endMonth` (String, 可选)：结束月份
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": {
      "totalAmount": 1000000,
      "averageAmount": 10000,
      "employeeCount": 100
    }
  }
  ```

---

### 7.6 请假审批流接口

#### 7.6.1 提交请假申请
- **接口地址**：`POST /admin/leave-application/add`
- **接口说明**：员工提交请假申请
- **请求参数**：
  ```json
  {
    "employeeId": 1,
    "leaveType": 1,
    "startDate": "2025-01-25",
    "endDate": "2025-01-27",
    "reason": "请假原因",
    "attachmentUrl": "附件URL（可选）"
  }
  ```
- **响应数据**：标准响应格式

#### 7.6.2 请假申请列表查询（分页）
- **接口地址**：`GET /admin/leave-application/page`
- **接口说明**：分页查询请假申请列表
- **请求参数**：
  - `page` (Integer, 必填)：页码
  - `size` (Integer, 必填)：每页数量
  - `employeeId` (Long, 可选)：员工ID
  - `leaveType` (Integer, 可选)：请假类型
  - `status` (Integer, 可选)：审批状态
  - `startDate` (String, 可选)：开始日期
  - `endDate` (String, 可选)：结束日期
- **响应数据**：分页响应格式

#### 7.6.3 请假申请详情
- **接口地址**：`GET /admin/leave-application/detail`
- **接口说明**：查询请假申请详情
- **请求参数**：
  - `id` (Long, 必填)：申请ID
- **响应数据**：标准响应格式，data为请假申请对象（包含审批记录）

#### 7.6.4 撤销请假申请
- **接口地址**：`POST /admin/leave-application/cancel`
- **接口说明**：撤销请假申请
- **请求参数**：
  - `id` (Long, 必填)：申请ID
- **响应数据**：标准响应格式

#### 7.6.5 审批请假申请
- **接口地址**：`POST /admin/leave-application/approve`
- **接口说明**：审批请假申请（通过/拒绝）
- **请求参数**：
  ```json
  {
    "applicationId": 1,
    "approvalStatus": 1,
    "approvalComment": "审批意见"
  }
  ```
  - `approvalStatus`：1-通过，2-拒绝
- **响应数据**：标准响应格式

#### 7.6.6 待审批列表查询
- **接口地址**：`GET /admin/leave-application/pending`
- **接口说明**：查询当前用户的待审批列表
- **请求参数**：
  - `page` (Integer, 必填)：页码
  - `size` (Integer, 必填)：每页数量
- **响应数据**：分页响应格式

#### 7.6.7 审批记录查询
- **接口地址**：`GET /admin/approval-record/list`
- **接口说明**：查询指定申请的审批记录
- **请求参数**：
  - `applicationId` (Long, 必填)：申请ID
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": [
      {
        "approvalLevel": 1,
        "approverName": "张三",
        "approvalStatus": 1,
        "approvalComment": "同意",
        "approvalTime": "2025-01-24 10:00:00"
      }
    ]
  }
  ```

#### 7.6.8 审批流程配置查询
- **接口地址**：`GET /admin/approval-flow/list`
- **接口说明**：查询审批流程配置列表
- **请求参数**：
  - `leaveType` (Integer, 可选)：请假类型
- **响应数据**：标准响应格式，data为审批流程配置列表

#### 7.6.9 新增审批流程配置
- **接口地址**：`POST /admin/approval-flow/add`
- **接口说明**：新增审批流程配置
- **请求参数**：审批流程配置对象（JSON）
- **响应数据**：标准响应格式

#### 7.6.10 更新审批流程配置
- **接口地址**：`POST /admin/approval-flow/update`
- **接口说明**：更新审批流程配置
- **请求参数**：审批流程配置对象（JSON，必须包含flowId）
- **响应数据**：标准响应格式

#### 7.6.11 删除审批流程配置
- **接口地址**：`GET /admin/approval-flow/delete`
- **接口说明**：删除审批流程配置
- **请求参数**：
  - `id` (Long, 必填)：流程ID
- **响应数据**：标准响应格式

#### 7.6.12 请假统计
- **接口地址**：`GET /admin/leave-application/statistics`
- **接口说明**：统计请假情况
- **请求参数**：
  - `employeeId` (Long, 可选)：员工ID
  - `departmentId` (Long, 可选)：部门ID
  - `startDate` (String, 可选)：开始日期
  - `endDate` (String, 可选)：结束日期
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": {
      "totalDays": 10,
      "annualLeaveDays": 5,
      "sickLeaveDays": 3,
      "personalLeaveDays": 2
    }
  }
  ```

#### 7.6.13 假期余额查询
- **接口地址**：`GET /admin/leave-balance/detail`
- **接口说明**：查询员工假期余额
- **请求参数**：
  - `employeeId` (Long, 必填)：员工ID
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": {
      "annualLeave": 10,
      "sickLeave": 5,
      "compensatoryLeave": 2
    }
  }
  ```

#### 7.6.14 更新假期余额
- **接口地址**：`POST /admin/leave-balance/update`
- **接口说明**：手动调整假期余额（HR管理员）
- **请求参数**：
  ```json
  {
    "employeeId": 1,
    "annualLeave": 10,
    "sickLeave": 5,
    "compensatoryLeave": 2,
    "remark": "调整原因"
  }
  ```
- **响应数据**：标准响应格式

#### 7.6.15 上传请假附件
- **接口地址**：`POST /admin/leave-application/upload-attachment`
- **接口说明**：上传请假附件（如病假证明）
- **请求参数**：multipart/form-data，文件字段名为 `file`
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": {
      "url": "附件URL"
    }
  }
  ```

---

### 7.7 通用接口

#### 7.7.1 文件上传
- **接口地址**：`POST /admin/file/upload`
- **接口说明**：通用文件上传接口
- **请求参数**：multipart/form-data，文件字段名为 `file`
- **响应数据**：
  ```json
  {
    "status": 0,
    "msg": "success",
    "data": {
      "url": "文件URL",
      "fileName": "文件名",
      "fileSize": 1024
    }
  }
  ```

#### 7.7.2 数据字典查询
- **接口地址**：`GET /admin/dict/list`
- **接口说明**：查询数据字典列表
- **请求参数**：
  - `dictType` (String, 可选)：字典类型
- **响应数据**：标准响应格式，data为字典列表

---

## 八、前端页面结构

### 7.1 路由结构
```
/dashboard - 系统首页
/employee - 员工档案管理
  /employee/list - 员工列表
  /employee/detail/:id - 员工详情
/department - 部门管理
  /department/tree - 部门树形结构
/attendance - 考勤管理
  /attendance/check - 打卡
  /attendance/record - 考勤记录
  /attendance/statistics - 考勤统计
/salary - 薪资管理
  /salary/record - 薪资记录
  /salary/generate - 薪资生成
  /salary/statistics - 薪资统计
/leave - 请假管理
  /leave/apply - 请假申请
  /leave/approval - 请假审批
  /leave/record - 请假记录
```

### 7.2 组件规范
- 使用Element Plus组件库
- 使用Composition API（script setup）
- 统一使用SCSS进行样式管理
- 使用Pinia进行状态管理

---

## 九、开发优先级

### 第一阶段（核心功能）
1. 员工档案管理
2. 部门架构管理
3. 用户认证与权限控制

### 第二阶段（考勤与请假）
1. 考勤打卡记录
2. 请假审批流

### 第三阶段（薪资管理）
1. 薪资发放记录
2. 薪资统计报表

### 第四阶段（优化与扩展）
1. 数据导出功能
2. 操作日志
3. 系统配置管理
4. 性能优化

---

## 十、技术要点

1. **后端**：
   - 使用MyBatis进行数据访问
   - 使用JPA注解简化实体类
   - 使用PageHelper进行分页
   - 使用JWT进行身份认证
   - 统一异常处理
   - 统一响应格式

2. **前端**：
   - 使用Vue 3 Composition API
   - 使用Element Plus UI组件
   - 使用Pinia进行状态管理
   - 使用Vue Router进行路由管理
   - 使用Axios进行HTTP请求
   - 统一请求拦截和响应处理

---

## 十一、注意事项

1. 所有时间字段统一使用 `LocalDateTime` 或 `LocalDate`
2. 金额字段统一使用 `BigDecimal`，避免精度丢失
3. 所有删除操作使用逻辑删除
4. 所有接口需要进行权限校验
5. 敏感操作需要记录操作日志
6. 前端需要做表单验证
7. 后端需要做参数校验
8. 注意数据安全，防止SQL注入、XSS攻击等
