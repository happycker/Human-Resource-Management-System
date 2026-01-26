package com.coding.service.impl;

import com.coding.entity.ApprovalFlow;
import com.coding.entity.ApprovalRecord;
import com.coding.entity.Department;
import com.coding.entity.Employee;
import com.coding.entity.LeaveApplication;
import com.coding.entity.LeaveBalance;
import com.coding.mapper.ApprovalFlowMapper;
import com.coding.mapper.ApprovalRecordMapper;
import com.coding.mapper.DepartmentMapper;
import com.coding.mapper.EmployeeMapper;
import com.coding.mapper.LeaveApplicationMapper;
import com.coding.mapper.LeaveBalanceMapper;
import com.coding.service.ILeaveApplicationService;
import com.coding.mybatis.utils.DomainUtil;
import com.coding.utils.R;
import org.springframework.stereotype.Service;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.coding.utils.RequestPage;
import com.coding.utils.PageResult;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import tk.mybatis.mapper.entity.Example;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 请假申请表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Slf4j
@AllArgsConstructor
@Service
public class LeaveApplicationServiceImpl implements ILeaveApplicationService {

    private final LeaveApplicationMapper leaveApplicationMapper;
    private final ApprovalRecordMapper approvalRecordMapper;
    private final ApprovalFlowMapper approvalFlowMapper;
    private final LeaveBalanceMapper leaveBalanceMapper;
    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;

    @Override
    public PageResult<LeaveApplication> page(Long employeeId, Integer leaveType, Integer status,
                                               String startDate, String endDate, @Validated RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(LeaveApplication.class) + " desc");

        Example example = new Example(LeaveApplication.class);
        Example.Criteria criteria = example.createCriteria();
        
        // 逻辑删除条件
        criteria.andEqualTo("deleted", 0);
        
        // 员工筛选
        if (employeeId != null) {
            criteria.andEqualTo("employeeId", employeeId);
        }
        
        // 请假类型筛选
        if (leaveType != null) {
            criteria.andEqualTo("leaveType", leaveType);
        }
        
        // 状态筛选
        if (status != null) {
            criteria.andEqualTo("status", status);
        }
        
        // 日期范围筛选
        if (StringUtils.hasText(startDate)) {
            criteria.andGreaterThanOrEqualTo("startDate", LocalDate.parse(startDate));
        }
        if (StringUtils.hasText(endDate)) {
            criteria.andLessThanOrEqualTo("endDate", LocalDate.parse(endDate));
        }

        List<LeaveApplication> list = leaveApplicationMapper.selectByExample(example);
        PageInfo<LeaveApplication> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<String> add(LeaveApplication application) {
        if (application == null) {
            return R.createByErrorMessage("添加失败");
        }
        
        // 计算请假天数
        if (application.getStartDate() != null && application.getEndDate() != null) {
            double days = calculateDaysBetween(application.getStartDate(), application.getEndDate());
            application.setDays(BigDecimal.valueOf(days));
        }
        
        // 检查假期余额（年假、调休需要检查余额）
        if (application.getLeaveType() == 1 || application.getLeaveType() == 7) {
            R<LeaveBalance> balanceResult = getLeaveBalance(application.getEmployeeId());
            if (balanceResult.getStatus() != 0) {
                return R.createByErrorMessage("获取假期余额失败");
            }
            LeaveBalance balance = balanceResult.getData();
            if (balance == null) {
                return R.createByErrorMessage("未找到假期余额记录，请联系HR");
            }
            
            BigDecimal availableBalance = BigDecimal.ZERO;
            if (application.getLeaveType() == 1) {
                availableBalance = balance.getAnnualLeave() != null ? balance.getAnnualLeave() : BigDecimal.ZERO;
            } else if (application.getLeaveType() == 7) {
                availableBalance = balance.getCompensatoryLeave() != null ? balance.getCompensatoryLeave() : BigDecimal.ZERO;
            }
            
            if (application.getDays().compareTo(availableBalance) > 0) {
                return R.createByErrorMessage(String.format("假期余额不足，可用余额：%.2f天", availableBalance.doubleValue()));
            }
        }
        
        // 获取审批流程配置
        R<ApprovalFlow> flowResult = getApprovalFlow(application.getLeaveType());
        if (flowResult.getStatus() != 0 || flowResult.getData() == null) {
            return R.createByErrorMessage("未找到审批流程配置，请联系HR");
        }
        
        ApprovalFlow flow = flowResult.getData();
        
        // 确定需要几级审批
        int maxLevel = 1;
        if (flow.getDaysThreshold() != null && application.getDays().compareTo(flow.getDaysThreshold()) > 0) {
            // 超过阈值，需要多级审批
            if (flow.getLevel2ApproverType() != null) {
                maxLevel = 2;
            }
            if (flow.getLevel3ApproverType() != null) {
                maxLevel = 3;
            }
        }
        
        // 获取第一级审批人
        Long firstApproverId = getApproverId(application.getEmployeeId(), flow.getLevel1ApproverType(), flow.getLevel1ApproverId());
        if (firstApproverId == null) {
            return R.createByErrorMessage("无法确定审批人，请联系HR");
        }
        
        // 设置状态和当前审批人
        if (maxLevel == 1) {
            application.setStatus(1); // 待审批
        } else {
            application.setStatus(2); // 审批中
        }
        application.setCurrentApproverId(firstApproverId);
        
        application.setCreateTime(LocalDateTime.now());
        application.setUpdateTime(LocalDateTime.now());
        application.setDeleted(0);
        
        int resultCount = leaveApplicationMapper.insertSelective(application);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }
        
        return R.createBySuccess();
    }

    @Override
    public R<String> update(LeaveApplication application) {
        if (application.getApplicationId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        LeaveApplication record = leaveApplicationMapper.selectByPrimaryKey(application.getApplicationId());
        if (record == null || record.getDeleted() == 1) {
            return R.createByErrorMessage("请假申请不存在");
        }
        
        // 只有待审批或审批中的申请可以修改
        if (record.getStatus() != 1 && record.getStatus() != 2) {
            return R.createByErrorMessage("该申请已无法修改");
        }
        
        // 重新计算请假天数
        if (application.getStartDate() != null && application.getEndDate() != null) {
            double days = calculateDaysBetween(application.getStartDate(), application.getEndDate());
            application.setDays(BigDecimal.valueOf(days));
        }
        
        application.setUpdateTime(LocalDateTime.now());
        int resultCount = leaveApplicationMapper.updateByPrimaryKeySelective(application);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> delete(long id) {
        LeaveApplication application = leaveApplicationMapper.selectByPrimaryKey(id);
        if (application == null || application.getDeleted() == 1) {
            return R.createByErrorMessage("请假申请不存在");
        }
        
        // 逻辑删除
        application.setDeleted(1);
        application.setUpdateTime(LocalDateTime.now());
        int resultCount = leaveApplicationMapper.updateByPrimaryKeySelective(application);
        if (resultCount == 0) {
            return R.createByErrorMessage("删除失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<LeaveApplication> findById(long id) {
        LeaveApplication application = leaveApplicationMapper.selectByPrimaryKey(id);
        if (application == null || application.getDeleted() == 1) {
            return R.createByErrorMessage("请假申请不存在");
        }
        return R.createBySuccess(application);
    }

    @Override
    public R<String> cancel(long id, Long employeeId) {
        LeaveApplication application = leaveApplicationMapper.selectByPrimaryKey(id);
        if (application == null || application.getDeleted() == 1) {
            return R.createByErrorMessage("请假申请不存在");
        }
        
        // 只能撤销自己的申请
        if (!application.getEmployeeId().equals(employeeId)) {
            return R.createByErrorMessage("只能撤销自己的申请");
        }
        
        // 只有待审批或审批中的申请可以撤销
        if (application.getStatus() != 1 && application.getStatus() != 2) {
            return R.createByErrorMessage("该申请已无法撤销");
        }
        
        application.setStatus(5); // 已取消
        application.setUpdateTime(LocalDateTime.now());
        int resultCount = leaveApplicationMapper.updateByPrimaryKeySelective(application);
        if (resultCount == 0) {
            return R.createByErrorMessage("撤销失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<Double> calculateDays(String startDate, String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            double days = calculateDaysBetween(start, end);
            return R.createBySuccess(days);
        } catch (Exception e) {
            log.error("计算请假天数失败", e);
            return R.createByErrorMessage("计算失败：" + e.getMessage());
        }
    }

    @Override
    public R<String> approve(Long applicationId, Long approverId, Integer approvalStatus, String approvalComment) {
        LeaveApplication application = leaveApplicationMapper.selectByPrimaryKey(applicationId);
        if (application == null || application.getDeleted() == 1) {
            return R.createByErrorMessage("请假申请不存在");
        }
        
        // 检查是否是当前审批人
        if (!application.getCurrentApproverId().equals(approverId)) {
            return R.createByErrorMessage("您不是当前审批人");
        }
        
        // 检查状态
        if (application.getStatus() != 1 && application.getStatus() != 2) {
            return R.createByErrorMessage("该申请已无法审批");
        }
        
        // 获取审批流程配置
        R<ApprovalFlow> flowResult = getApprovalFlow(application.getLeaveType());
        if (flowResult.getStatus() != 0 || flowResult.getData() == null) {
            return R.createByErrorMessage("未找到审批流程配置");
        }
        ApprovalFlow flow = flowResult.getData();
        
        // 获取已审批记录，确定当前审批层级
        Example recordExample = new Example(ApprovalRecord.class);
        Example.Criteria recordCriteria = recordExample.createCriteria();
        recordCriteria.andEqualTo("applicationId", applicationId);
        recordExample.setOrderByClause("approval_level DESC");
        List<ApprovalRecord> records = approvalRecordMapper.selectByExample(recordExample);
        
        int currentLevel = 1;
        if (records != null && !records.isEmpty()) {
            // 找到最高审批层级
            int maxLevel = records.stream()
                .mapToInt(ApprovalRecord::getApprovalLevel)
                .max()
                .orElse(0);
            currentLevel = maxLevel + 1;
        }
        
        // 创建审批记录
        ApprovalRecord record = new ApprovalRecord();
        record.setApplicationId(applicationId);
        record.setApproverId(approverId);
        record.setApprovalLevel(currentLevel);
        record.setApprovalStatus(approvalStatus);
        record.setApprovalComment(approvalComment);
        record.setApprovalTime(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());
        approvalRecordMapper.insertSelective(record);
        
        // 如果拒绝，直接结束流程
        if (approvalStatus == 2) {
            application.setStatus(4); // 已拒绝
            application.setCurrentApproverId(null);
            application.setUpdateTime(LocalDateTime.now());
            leaveApplicationMapper.updateByPrimaryKeySelective(application);
            return R.createBySuccess();
        }
        
        // 如果通过，判断是否还有下一级审批
        int maxLevel = 1;
        if (flow.getDaysThreshold() != null && application.getDays().compareTo(flow.getDaysThreshold()) > 0) {
            if (flow.getLevel2ApproverType() != null) {
                maxLevel = 2;
            }
            if (flow.getLevel3ApproverType() != null) {
                maxLevel = 3;
            }
        }
        
        if (currentLevel >= maxLevel) {
            // 所有审批都通过了
            application.setStatus(3); // 已通过
            application.setCurrentApproverId(null);
            application.setUpdateTime(LocalDateTime.now());
            leaveApplicationMapper.updateByPrimaryKeySelective(application);
            
            // 扣减假期余额
            deductLeaveBalance(application);
        } else {
            // 进入下一级审批
            Long nextApproverId = null;
            if (currentLevel == 1 && flow.getLevel2ApproverType() != null) {
                nextApproverId = getApproverId(application.getEmployeeId(), flow.getLevel2ApproverType(), flow.getLevel2ApproverId());
            } else if (currentLevel == 2 && flow.getLevel3ApproverType() != null) {
                nextApproverId = getApproverId(application.getEmployeeId(), flow.getLevel3ApproverType(), flow.getLevel3ApproverId());
            }
            
            if (nextApproverId == null) {
                // 无法确定下一级审批人，直接通过
                application.setStatus(3); // 已通过
                application.setCurrentApproverId(null);
                application.setUpdateTime(LocalDateTime.now());
                leaveApplicationMapper.updateByPrimaryKeySelective(application);
                deductLeaveBalance(application);
            } else {
                application.setStatus(2); // 审批中
                application.setCurrentApproverId(nextApproverId);
                application.setUpdateTime(LocalDateTime.now());
                leaveApplicationMapper.updateByPrimaryKeySelective(application);
            }
        }
        
        return R.createBySuccess();
    }

    @Override
    public PageResult<LeaveApplication> getPendingApprovals(Long approverId, @Validated RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(LeaveApplication.class) + " desc");

        Example example = new Example(LeaveApplication.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("deleted", 0);
        criteria.andEqualTo("currentApproverId", approverId);
        criteria.andIn("status", Arrays.asList(1, 2)); // 待审批或审批中

        List<LeaveApplication> list = leaveApplicationMapper.selectByExample(example);
        PageInfo<LeaveApplication> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<List<ApprovalRecord>> getApprovalRecords(Long applicationId) {
        Example example = new Example(ApprovalRecord.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("applicationId", applicationId);
        example.setOrderByClause("approval_level ASC, approval_time ASC");
        List<ApprovalRecord> list = approvalRecordMapper.selectByExample(example);
        return R.createBySuccess(list);
    }

    @Override
    public R<ApprovalFlow> getApprovalFlow(Integer leaveType) {
        Example example = new Example(ApprovalFlow.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("leaveType", leaveType);
        criteria.andEqualTo("status", 1); // 启用状态
        List<ApprovalFlow> list = approvalFlowMapper.selectByExample(example);
        if (list != null && !list.isEmpty()) {
            return R.createBySuccess(list.get(0));
        }
        return R.createByErrorMessage("未找到审批流程配置");
    }

    @Override
    public R<String> saveApprovalFlow(ApprovalFlow flow) {
        if (flow.getFlowId() == null) {
            // 新增
            flow.setCreateTime(LocalDateTime.now());
            flow.setUpdateTime(LocalDateTime.now());
            if (flow.getStatus() == null) {
                flow.setStatus(1);
            }
            approvalFlowMapper.insertSelective(flow);
        } else {
            // 更新
            flow.setUpdateTime(LocalDateTime.now());
            approvalFlowMapper.updateByPrimaryKeySelective(flow);
        }
        return R.createBySuccess();
    }

    @Override
    public R<List<ApprovalFlow>> getAllApprovalFlows() {
        Example example = new Example(ApprovalFlow.class);
        example.setOrderByClause("leave_type ASC");
        List<ApprovalFlow> list = approvalFlowMapper.selectByExample(example);
        return R.createBySuccess(list);
    }

    @Override
    public R<LeaveBalance> getLeaveBalance(Long employeeId) {
        Example example = new Example(LeaveBalance.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("employeeId", employeeId);
        List<LeaveBalance> list = leaveBalanceMapper.selectByExample(example);
        if (list != null && !list.isEmpty()) {
            return R.createBySuccess(list.get(0));
        }
        // 如果没有记录，创建一个默认记录
        LeaveBalance balance = new LeaveBalance();
        balance.setEmployeeId(employeeId);
        balance.setAnnualLeave(BigDecimal.ZERO);
        balance.setSickLeave(BigDecimal.ZERO);
        balance.setCompensatoryLeave(BigDecimal.ZERO);
        balance.setCreateTime(LocalDateTime.now());
        balance.setUpdateTime(LocalDateTime.now());
        leaveBalanceMapper.insertSelective(balance);
        return R.createBySuccess(balance);
    }

    @Override
    public R<String> updateLeaveBalance(LeaveBalance balance) {
        if (balance.getBalanceId() == null) {
            // 新增
            balance.setCreateTime(LocalDateTime.now());
            balance.setUpdateTime(LocalDateTime.now());
            leaveBalanceMapper.insertSelective(balance);
        } else {
            // 更新
            balance.setUpdateTime(LocalDateTime.now());
            leaveBalanceMapper.updateByPrimaryKeySelective(balance);
        }
        return R.createBySuccess();
    }

    @Override
    public R<Map<String, Object>> getStatistics(Long employeeId, Long departmentId, String startDate, String endDate) {
        Example example = new Example(LeaveApplication.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("deleted", 0);
        
        if (employeeId != null) {
            criteria.andEqualTo("employeeId", employeeId);
        }
        
        if (StringUtils.hasText(startDate)) {
            criteria.andGreaterThanOrEqualTo("startDate", LocalDate.parse(startDate));
        }
        if (StringUtils.hasText(endDate)) {
            criteria.andLessThanOrEqualTo("endDate", LocalDate.parse(endDate));
        }
        
        List<LeaveApplication> list = leaveApplicationMapper.selectByExample(example);
        
        // 如果指定了部门，需要过滤
        if (departmentId != null) {
            List<Long> employeeIds = new ArrayList<>();
            Employee empQuery = new Employee();
            empQuery.setDepartmentId(departmentId);
            empQuery.setDeleted(0);
            List<Employee> employees = employeeMapper.select(empQuery);
            for (Employee emp : employees) {
                employeeIds.add(emp.getEmployeeId());
            }
            
            list = list.stream()
                .filter(a -> employeeIds.contains(a.getEmployeeId()))
                .collect(java.util.stream.Collectors.toList());
        }
        
        Map<String, Object> statistics = new HashMap<>();
        int totalCount = list.size();
        int pendingCount = 0;
        int approvedCount = 0;
        int rejectedCount = 0;
        int cancelledCount = 0;
        BigDecimal totalDays = BigDecimal.ZERO;
        
        Map<Integer, Integer> typeCount = new HashMap<>();
        Map<Integer, BigDecimal> typeDays = new HashMap<>();
        
        for (LeaveApplication app : list) {
            // 状态统计
            if (app.getStatus() == 1 || app.getStatus() == 2) {
                pendingCount++;
            } else if (app.getStatus() == 3) {
                approvedCount++;
            } else if (app.getStatus() == 4) {
                rejectedCount++;
            } else if (app.getStatus() == 5) {
                cancelledCount++;
            }
            
            // 总天数
            if (app.getDays() != null) {
                totalDays = totalDays.add(app.getDays());
            }
            
            // 类型统计
            if (app.getLeaveType() != null) {
                typeCount.put(app.getLeaveType(), typeCount.getOrDefault(app.getLeaveType(), 0) + 1);
                if (app.getDays() != null) {
                    typeDays.put(app.getLeaveType(), typeDays.getOrDefault(app.getLeaveType(), BigDecimal.ZERO).add(app.getDays()));
                }
            }
        }
        
        statistics.put("totalCount", totalCount);
        statistics.put("pendingCount", pendingCount);
        statistics.put("approvedCount", approvedCount);
        statistics.put("rejectedCount", rejectedCount);
        statistics.put("cancelledCount", cancelledCount);
        statistics.put("totalDays", totalDays);
        statistics.put("typeCount", typeCount);
        statistics.put("typeDays", typeDays);
        
        return R.createBySuccess(statistics);
    }

    /**
     * 计算请假天数（排除周末）
     */
    private double calculateDaysBetween(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            return 0;
        }
        
        long days = 0;
        LocalDate current = start;
        while (!current.isAfter(end)) {
            DayOfWeek dayOfWeek = current.getDayOfWeek();
            if (dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY) {
                days++;
            }
            current = current.plusDays(1);
        }
        return days;
    }

    /**
     * 获取审批人ID
     * @param employeeId 员工ID
     * @param approverType 审批人类型（1-直接上级，2-部门经理，3-指定人员）
     * @param specifiedApproverId 指定审批人ID（当approverType=3时使用）
     * @return 审批人ID
     */
    private Long getApproverId(Long employeeId, Integer approverType, Long specifiedApproverId) {
        if (approverType == null) {
            return null;
        }
        
        Employee employee = employeeMapper.selectByPrimaryKey(employeeId);
        if (employee == null) {
            return null;
        }
        
        if (approverType == 3) {
            // 指定人员
            return specifiedApproverId;
        } else if (approverType == 2) {
            // 部门经理
            if (employee.getDepartmentId() == null) {
                return null;
            }
            Department department = departmentMapper.selectByPrimaryKey(employee.getDepartmentId());
            if (department == null || department.getManagerId() == null) {
                return null;
            }
            return department.getManagerId();
        } else if (approverType == 1) {
            // 直接上级（简化处理，使用部门经理）
            if (employee.getDepartmentId() == null) {
                return null;
            }
            Department department = departmentMapper.selectByPrimaryKey(employee.getDepartmentId());
            if (department == null || department.getManagerId() == null) {
                return null;
            }
            return department.getManagerId();
        }
        
        return null;
    }

    /**
     * 扣减假期余额
     */
    private void deductLeaveBalance(LeaveApplication application) {
        try {
            R<LeaveBalance> balanceResult = getLeaveBalance(application.getEmployeeId());
            if (balanceResult.getStatus() != 0 || balanceResult.getData() == null) {
                log.warn("扣减假期余额失败，未找到余额记录：employeeId={}", application.getEmployeeId());
                return;
            }
            
            LeaveBalance balance = balanceResult.getData();
            
            if (application.getLeaveType() == 1) {
                // 年假
                BigDecimal newBalance = balance.getAnnualLeave().subtract(application.getDays());
                balance.setAnnualLeave(newBalance.max(BigDecimal.ZERO));
            } else if (application.getLeaveType() == 7) {
                // 调休
                BigDecimal newBalance = balance.getCompensatoryLeave().subtract(application.getDays());
                balance.setCompensatoryLeave(newBalance.max(BigDecimal.ZERO));
            }
            
            balance.setUpdateTime(LocalDateTime.now());
            leaveBalanceMapper.updateByPrimaryKeySelective(balance);
        } catch (Exception e) {
            log.error("扣减假期余额失败", e);
        }
    }
}
