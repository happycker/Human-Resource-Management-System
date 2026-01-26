package com.coding.controller;

import com.coding.entity.Attendance;
import com.coding.entity.AttendanceRule;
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
import com.coding.service.IAttendanceService;
import com.coding.utils.HttpKit;
import io.swagger.annotations.ApiParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;

/**
 * <p>
 * 考勤记录表 前端控制器
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Slf4j
@Api(tags = "考勤管理")
@RequestMapping(Const.API + "attendance")
@RequiredArgsConstructor
@RestController
public class AttendanceController {

    private final IAttendanceService attendanceService;

    @ApiOperation("分页查询考勤记录")
    @GetMapping("page")
    public PageResult<Attendance> page(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer status,
            @Validated RequestPage param) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;
        return attendanceService.page(employeeId, start, end, status, param);
    }

    @ApiOperation("上班打卡")
    @PostMapping("check-in")
    public R<String> checkIn(@RequestParam(required = false) Long employeeId) {
        // 如果未传入employeeId，从当前登录用户获取
        Long empId = employeeId;
        if (empId == null) {
            Long userId = HttpKit.getUserId();
            if (userId == null) {
                return R.createByErrorMessage("未登录");
            }
            // TODO: 根据userId查询对应的employeeId
            // 这里暂时使用userId作为employeeId，实际应该查询employee表
            empId = userId;
        }
        return attendanceService.checkIn(empId);
    }

    @ApiOperation("下班打卡")
    @PostMapping("check-out")
    public R<String> checkOut(@RequestParam(required = false) Long employeeId) {
        // 如果未传入employeeId，从当前登录用户获取
        Long empId = employeeId;
        if (empId == null) {
            Long userId = HttpKit.getUserId();
            if (userId == null) {
                return R.createByErrorMessage("未登录");
            }
            // TODO: 根据userId查询对应的employeeId
            empId = userId;
        }
        return attendanceService.checkOut(empId);
    }

    @ApiOperation("获取今日考勤记录")
    @GetMapping("today")
    public R<Attendance> getTodayAttendance(@RequestParam(required = false) Long employeeId) {
        // 如果未传入employeeId，从当前登录用户获取
        Long empId = employeeId;
        if (empId == null) {
            Long userId = HttpKit.getUserId();
            if (userId == null) {
                return R.createByErrorMessage("未登录");
            }
            // TODO: 根据userId查询对应的employeeId
            empId = userId;
        }
        return attendanceService.getTodayAttendance(empId);
    }

    /**
     * 新增考勤记录（补录）
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("新增考勤记录（补录）")
    @PostMapping("add")
    public R<String> add(@RequestBody @Validated Attendance attendance) {
        return attendanceService.add(attendance);
    }

    /**
     * 删除考勤记录
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("删除考勤记录")
    @GetMapping("delete")
    public R<String> delete(@RequestParam long id) {
        return attendanceService.delete(id);
    }

    /**
     * 更新考勤记录
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("根据主键更新考勤记录")
    @PostMapping("update")
    public R<String> update(@RequestBody @Valid Attendance attendance) {
        if (attendance.getAttendanceId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        return attendanceService.update(attendance);
    }

    /**
     * 查询 根据主键 id 查询
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("查询考勤记录详情")
    @GetMapping("detail")
    public R<Attendance> findById(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return attendanceService.findById(id);
    }

    @ApiOperation("获取考勤统计")
    @GetMapping("statistics")
    public R<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;
        return attendanceService.getStatistics(employeeId, start, end);
    }

    @ApiOperation("获取当前启用的考勤规则")
    @GetMapping("rule/active")
    public R<AttendanceRule> getActiveRule() {
        return attendanceService.getActiveRule();
    }

    @ApiOperation("获取所有考勤规则")
    @GetMapping("rule/list")
    public R<List<AttendanceRule>> getAllRules() {
        return attendanceService.getAllRules();
    }

    @ApiOperation("新增考勤规则")
    @PostMapping("rule/add")
    public R<String> addRule(@RequestBody @Validated AttendanceRule rule) {
        return attendanceService.addRule(rule);
    }

    @ApiOperation("更新考勤规则")
    @PostMapping("rule/update")
    public R<String> updateRule(@RequestBody @Valid AttendanceRule rule) {
        if (rule.getRuleId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        return attendanceService.updateRule(rule);
    }

    @ApiOperation("删除考勤规则")
    @GetMapping("rule/delete")
    public R<String> deleteRule(@RequestParam long id) {
        return attendanceService.deleteRule(id);
    }
}
