package com.coding.controller;

import com.coding.entity.LeaveApplication;
import com.coding.entity.ApprovalRecord;
import com.coding.entity.ApprovalFlow;
import com.coding.entity.LeaveBalance;
import com.coding.utils.R;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import com.coding.common.Const;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import io.swagger.annotations.ApiOperation;
import com.coding.service.ILeaveApplicationService;
import io.swagger.annotations.ApiParam;

import java.util.List;
import java.util.Map;
import javax.validation.Valid;

/**
 * <p>
 * 请假申请表 前端控制器
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Slf4j
@Api(tags = "请假管理")
@RequestMapping(Const.API + "leave")
@RequiredArgsConstructor
@RestController
public class LeaveApplicationController {

    private final ILeaveApplicationService leaveApplicationService;

    @ApiOperation("分页查询请假申请")
    @GetMapping("page")
    public PageResult<LeaveApplication> page(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Integer leaveType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @Validated RequestPage param) {
        return leaveApplicationService.page(employeeId, leaveType, status, startDate, endDate, param);
    }

    @ApiOperation("新增请假申请")
    @PostMapping("add")
    public R<String> add(@RequestBody @Validated LeaveApplication application) {
        return leaveApplicationService.add(application);
    }

    @ApiOperation("删除请假申请")
    @GetMapping("delete")
    public R<String> delete(@RequestParam long id) {
        return leaveApplicationService.delete(id);
    }

    @ApiOperation("更新请假申请")
    @PostMapping("update")
    public R<String> update(@RequestBody @Valid LeaveApplication application) {
        if (application.getApplicationId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        return leaveApplicationService.update(application);
    }

    @ApiOperation("查询请假申请详情")
    @GetMapping("detail")
    public R<LeaveApplication> findById(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return leaveApplicationService.findById(id);
    }

    @ApiOperation("撤销请假申请")
    @PostMapping("cancel")
    public R<String> cancel(@RequestParam long id, @RequestParam Long employeeId) {
        return leaveApplicationService.cancel(id, employeeId);
    }

    @ApiOperation("计算请假天数")
    @GetMapping("calculate-days")
    public R<Double> calculateDays(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return leaveApplicationService.calculateDays(startDate, endDate);
    }

    @ApiOperation("审批请假申请")
    @PostMapping("approve")
    public R<String> approve(
            @RequestParam Long applicationId,
            @RequestParam Long approverId,
            @RequestParam Integer approvalStatus,
            @RequestParam(required = false) String approvalComment) {
        return leaveApplicationService.approve(applicationId, approverId, approvalStatus, approvalComment);
    }

    @ApiOperation("获取待审批列表")
    @GetMapping("pending-approvals")
    public PageResult<LeaveApplication> getPendingApprovals(
            @RequestParam Long approverId,
            @Validated RequestPage param) {
        return leaveApplicationService.getPendingApprovals(approverId, param);
    }

    @ApiOperation("获取审批记录列表")
    @GetMapping("approval-records")
    public R<List<ApprovalRecord>> getApprovalRecords(@RequestParam Long applicationId) {
        return leaveApplicationService.getApprovalRecords(applicationId);
    }

    @ApiOperation("获取审批流程配置")
    @GetMapping("approval-flow")
    public R<ApprovalFlow> getApprovalFlow(@RequestParam Integer leaveType) {
        return leaveApplicationService.getApprovalFlow(leaveType);
    }

    @ApiOperation("保存审批流程配置")
    @PostMapping("approval-flow/save")
    public R<String> saveApprovalFlow(@RequestBody @Valid ApprovalFlow flow) {
        return leaveApplicationService.saveApprovalFlow(flow);
    }

    @ApiOperation("获取所有审批流程配置")
    @GetMapping("approval-flow/list")
    public R<List<ApprovalFlow>> getAllApprovalFlows() {
        return leaveApplicationService.getAllApprovalFlows();
    }

    @ApiOperation("获取假期余额")
    @GetMapping("balance")
    public R<LeaveBalance> getLeaveBalance(@RequestParam Long employeeId) {
        return leaveApplicationService.getLeaveBalance(employeeId);
    }

    @ApiOperation("更新假期余额")
    @PostMapping("balance/update")
    public R<String> updateLeaveBalance(@RequestBody @Valid LeaveBalance balance) {
        return leaveApplicationService.updateLeaveBalance(balance);
    }

    @ApiOperation("获取请假统计")
    @GetMapping("statistics")
    public R<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return leaveApplicationService.getStatistics(employeeId, departmentId, startDate, endDate);
    }
}
