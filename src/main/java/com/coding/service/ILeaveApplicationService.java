package com.coding.service;

import com.coding.entity.LeaveApplication;
import com.coding.entity.ApprovalRecord;
import com.coding.entity.ApprovalFlow;
import com.coding.entity.LeaveBalance;
import com.coding.utils.R;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 请假申请表 服务类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
public interface ILeaveApplicationService {

    /**
     * 分页查询请假申请
     * @param employeeId 员工ID（可选，不传则查询所有）
     * @param leaveType 请假类型（可选）
     * @param status 状态（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param param 分页参数
     * @return 分页结果
     */
    PageResult<LeaveApplication> page(Long employeeId, Integer leaveType, Integer status, 
                                      String startDate, String endDate, @Validated RequestPage param);

    /**
     * 新增请假申请
     */
    R<String> add(LeaveApplication application);

    /**
     * 更新请假申请
     */
    R<String> update(LeaveApplication application);

    /**
     * 删除请假申请（逻辑删除）
     */
    R<String> delete(long id);

    /**
     * 根据主键 id 查询
     */
    R<LeaveApplication> findById(long id);

    /**
     * 撤销请假申请
     */
    R<String> cancel(long id, Long employeeId);

    /**
     * 计算请假天数（排除周末）
     */
    R<Double> calculateDays(String startDate, String endDate);

    /**
     * 审批请假申请
     * @param applicationId 申请ID
     * @param approverId 审批人ID
     * @param approvalStatus 审批结果（1-通过，2-拒绝）
     * @param approvalComment 审批意见
     * @return 结果
     */
    R<String> approve(Long applicationId, Long approverId, Integer approvalStatus, String approvalComment);

    /**
     * 获取待审批列表
     * @param approverId 审批人ID
     * @param param 分页参数
     * @return 分页结果
     */
    PageResult<LeaveApplication> getPendingApprovals(Long approverId, @Validated RequestPage param);

    /**
     * 获取审批记录列表
     * @param applicationId 申请ID
     * @return 审批记录列表
     */
    R<List<ApprovalRecord>> getApprovalRecords(Long applicationId);

    /**
     * 获取审批流程配置
     * @param leaveType 请假类型
     * @return 审批流程配置
     */
    R<ApprovalFlow> getApprovalFlow(Integer leaveType);

    /**
     * 保存审批流程配置
     */
    R<String> saveApprovalFlow(ApprovalFlow flow);

    /**
     * 获取所有审批流程配置
     */
    R<List<ApprovalFlow>> getAllApprovalFlows();

    /**
     * 获取假期余额
     * @param employeeId 员工ID
     * @return 假期余额
     */
    R<LeaveBalance> getLeaveBalance(Long employeeId);

    /**
     * 更新假期余额
     */
    R<String> updateLeaveBalance(LeaveBalance balance);

    /**
     * 获取请假统计
     * @param employeeId 员工ID（可选）
     * @param departmentId 部门ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 统计信息
     */
    R<Map<String, Object>> getStatistics(Long employeeId, Long departmentId, String startDate, String endDate);
}
