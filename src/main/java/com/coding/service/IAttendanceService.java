package com.coding.service;

import com.coding.entity.Attendance;
import com.coding.entity.AttendanceRule;
import com.coding.utils.R;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考勤记录表 服务类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
public interface IAttendanceService {

    /**
     * 分页查询考勤记录
     * @param employeeId 员工ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param status 考勤状态（可选）
     * @param param 分页参数
     * @return 分页结果
     */
    PageResult<Attendance> page(Long employeeId, LocalDate startDate, LocalDate endDate, Integer status, @Validated RequestPage param);

    /**
     * 上班打卡
     * @param employeeId 员工ID
     * @return 打卡结果
     */
    R<String> checkIn(Long employeeId);

    /**
     * 下班打卡
     * @param employeeId 员工ID
     * @return 打卡结果
     */
    R<String> checkOut(Long employeeId);

    /**
     * 获取今日考勤记录
     * @param employeeId 员工ID
     * @return 考勤记录
     */
    R<Attendance> getTodayAttendance(Long employeeId);

    /**
     * 新增考勤记录（补录）
     * @param attendance 考勤记录
     * @return 结果
     */
    R<String> add(Attendance attendance);

    /**
     * 更新考勤记录
     * @param attendance 考勤记录
     * @return 结果
     */
    R<String> update(Attendance attendance);

    /**
     * 删除考勤记录（逻辑删除）
     * @param id 考勤记录ID
     * @return 结果
     */
    R<String> delete(long id);

    /**
     * 根据主键 id 查询
     * @param id 考勤记录ID
     * @return 考勤记录
     */
    R<Attendance> findById(long id);

    /**
     * 获取考勤统计
     * @param employeeId 员工ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计信息
     */
    R<Map<String, Object>> getStatistics(Long employeeId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取当前启用的考勤规则
     * @return 考勤规则
     */
    R<AttendanceRule> getActiveRule();

    /**
     * 获取所有考勤规则
     * @return 考勤规则列表
     */
    R<List<AttendanceRule>> getAllRules();

    /**
     * 新增考勤规则
     * @param rule 考勤规则
     * @return 结果
     */
    R<String> addRule(AttendanceRule rule);

    /**
     * 更新考勤规则
     * @param rule 考勤规则
     * @return 结果
     */
    R<String> updateRule(AttendanceRule rule);

    /**
     * 删除考勤规则
     * @param id 规则ID
     * @return 结果
     */
    R<String> deleteRule(long id);
}
