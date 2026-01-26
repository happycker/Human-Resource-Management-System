package com.coding.service.impl;

import com.coding.entity.Attendance;
import com.coding.entity.AttendanceRule;
import com.coding.entity.Employee;
import com.coding.mapper.AttendanceMapper;
import com.coding.mapper.AttendanceRuleMapper;
import com.coding.mapper.EmployeeMapper;
import com.coding.service.IAttendanceService;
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
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考勤记录表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Slf4j
@AllArgsConstructor
@Service
public class AttendanceServiceImpl implements IAttendanceService {

    private final AttendanceMapper attendanceMapper;
    private final AttendanceRuleMapper attendanceRuleMapper;
    private final EmployeeMapper employeeMapper;

    @Override
    public PageResult<Attendance> page(Long employeeId, LocalDate startDate, LocalDate endDate, Integer status, @Validated RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(Attendance.class) + " desc");

        Example example = new Example(Attendance.class);
        Example.Criteria criteria = example.createCriteria();
        
        // 逻辑删除条件
        criteria.andEqualTo("deleted", 0);
        
        // 员工筛选
        if (employeeId != null) {
            criteria.andEqualTo("employeeId", employeeId);
        }
        
        // 日期范围筛选
        if (startDate != null) {
            criteria.andGreaterThanOrEqualTo("attendanceDate", startDate);
        }
        if (endDate != null) {
            criteria.andLessThanOrEqualTo("attendanceDate", endDate);
        }
        
        // 状态筛选
        if (status != null) {
            criteria.andEqualTo("status", status);
        }

        List<Attendance> list = attendanceMapper.selectByExample(example);
        PageInfo<Attendance> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<String> checkIn(Long employeeId) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        
        // 检查今天是否已经打过上班卡
        Attendance todayAttendance = getTodayAttendanceRecord(employeeId, today);
        if (todayAttendance != null && todayAttendance.getCheckInTime() != null) {
            return R.createByErrorMessage("今天已经打过上班卡了");
        }
        
        // 获取考勤规则
        AttendanceRule rule = getActiveAttendanceRule();
        if (rule == null) {
            return R.createByErrorMessage("未配置考勤规则，请联系管理员");
        }
        
        // 判断是否迟到
        LocalTime workStartTime = rule.getWorkStartTime();
        LocalTime checkInTime = now.toLocalTime();
        int lateMinutes = 0;
        Integer attendanceStatus = 1; // 默认正常
        
        if (checkInTime.isAfter(workStartTime)) {
            long minutes = ChronoUnit.MINUTES.between(workStartTime, checkInTime);
            if (minutes > rule.getLateThreshold()) {
                lateMinutes = (int) minutes;
                attendanceStatus = 2; // 迟到
            }
        }
        
        // 创建或更新考勤记录
        if (todayAttendance == null) {
            todayAttendance = new Attendance();
            todayAttendance.setEmployeeId(employeeId);
            todayAttendance.setAttendanceDate(today);
            todayAttendance.setCreateTime(now);
            todayAttendance.setDeleted(0);
        }
        
        todayAttendance.setCheckInTime(now);
        todayAttendance.setLateMinutes(lateMinutes);
        todayAttendance.setStatus(attendanceStatus);
        todayAttendance.setUpdateTime(now);
        
        if (todayAttendance.getAttendanceId() == null) {
            attendanceMapper.insertSelective(todayAttendance);
        } else {
            attendanceMapper.updateByPrimaryKeySelective(todayAttendance);
        }
        
        String message = lateMinutes > 0 ? String.format("打卡成功，迟到 %d 分钟", lateMinutes) : "打卡成功";
        return R.createBySuccess(message);
    }

    @Override
    public R<String> checkOut(Long employeeId) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        
        // 获取今天的考勤记录
        Attendance todayAttendance = getTodayAttendanceRecord(employeeId, today);
        if (todayAttendance == null || todayAttendance.getCheckInTime() == null) {
            return R.createByErrorMessage("请先进行上班打卡");
        }
        
        if (todayAttendance.getCheckOutTime() != null) {
            return R.createByErrorMessage("今天已经打过下班卡了");
        }
        
        // 获取考勤规则
        AttendanceRule rule = getActiveAttendanceRule();
        if (rule == null) {
            return R.createByErrorMessage("未配置考勤规则，请联系管理员");
        }
        
        // 判断是否早退
        LocalTime workEndTime = rule.getWorkEndTime();
        LocalTime checkOutTime = now.toLocalTime();
        int earlyMinutes = 0;
        Integer attendanceStatus = todayAttendance.getStatus(); // 保持原有状态
        
        if (checkOutTime.isBefore(workEndTime)) {
            long minutes = ChronoUnit.MINUTES.between(checkOutTime, workEndTime);
            if (minutes > rule.getEarlyThreshold()) {
                earlyMinutes = (int) minutes;
                // 如果之前是正常，改为早退；如果之前是迟到，保持迟到状态
                if (attendanceStatus == 1) {
                    attendanceStatus = 3; // 早退
                }
            }
        }
        
        // 计算工作时长
        BigDecimal workHours = calculateWorkHours(todayAttendance.getCheckInTime(), now);
        
        // 更新考勤记录
        todayAttendance.setCheckOutTime(now);
        todayAttendance.setEarlyMinutes(earlyMinutes);
        todayAttendance.setWorkHours(workHours);
        todayAttendance.setStatus(attendanceStatus);
        todayAttendance.setUpdateTime(now);
        
        attendanceMapper.updateByPrimaryKeySelective(todayAttendance);
        
        String message = earlyMinutes > 0 ? String.format("打卡成功，早退 %d 分钟", earlyMinutes) : "打卡成功";
        return R.createBySuccess(message);
    }

    @Override
    public R<Attendance> getTodayAttendance(Long employeeId) {
        LocalDate today = LocalDate.now();
        Attendance attendance = getTodayAttendanceRecord(employeeId, today);
        if (attendance == null) {
            return R.createBySuccess(null);
        }
        return R.createBySuccess(attendance);
    }

    @Override
    public R<String> add(Attendance attendance) {
        if (attendance == null) {
            return R.createByErrorMessage("添加失败");
        }
        
        // 检查该员工该日期是否已有考勤记录
        Attendance existAttendance = getTodayAttendanceRecord(attendance.getEmployeeId(), attendance.getAttendanceDate());
        if (existAttendance != null) {
            return R.createByErrorMessage("该日期已有考勤记录");
        }
        
        // 如果没有设置状态，默认为正常
        if (attendance.getStatus() == null) {
            attendance.setStatus(1);
        }
        
        // 计算工作时长
        if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
            attendance.setWorkHours(calculateWorkHours(attendance.getCheckInTime(), attendance.getCheckOutTime()));
        }
        
        attendance.setCreateTime(LocalDateTime.now());
        attendance.setUpdateTime(LocalDateTime.now());
        attendance.setDeleted(0);
        
        int resultCount = attendanceMapper.insertSelective(attendance);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> update(Attendance attendance) {
        if (attendance.getAttendanceId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        Attendance record = attendanceMapper.selectByPrimaryKey(attendance.getAttendanceId());
        if (record == null || record.getDeleted() == 1) {
            return R.createByErrorMessage("考勤记录不存在");
        }
        
        // 重新计算工作时长
        if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
            attendance.setWorkHours(calculateWorkHours(attendance.getCheckInTime(), attendance.getCheckOutTime()));
        }
        
        attendance.setUpdateTime(LocalDateTime.now());
        int resultCount = attendanceMapper.updateByPrimaryKeySelective(attendance);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> delete(long id) {
        Attendance attendance = attendanceMapper.selectByPrimaryKey(id);
        if (attendance == null || attendance.getDeleted() == 1) {
            return R.createByErrorMessage("考勤记录不存在");
        }
        
        // 逻辑删除
        attendance.setDeleted(1);
        attendance.setUpdateTime(LocalDateTime.now());
        int resultCount = attendanceMapper.updateByPrimaryKeySelective(attendance);
        if (resultCount == 0) {
            return R.createByErrorMessage("删除失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<Attendance> findById(long id) {
        Attendance attendance = attendanceMapper.selectByPrimaryKey(id);
        if (attendance == null || attendance.getDeleted() == 1) {
            return R.createByErrorMessage("考勤记录不存在");
        }
        return R.createBySuccess(attendance);
    }

    @Override
    public R<Map<String, Object>> getStatistics(Long employeeId, LocalDate startDate, LocalDate endDate) {
        Example example = new Example(Attendance.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("employeeId", employeeId);
        criteria.andEqualTo("deleted", 0);
        
        if (startDate != null) {
            criteria.andGreaterThanOrEqualTo("attendanceDate", startDate);
        }
        if (endDate != null) {
            criteria.andLessThanOrEqualTo("attendanceDate", endDate);
        }
        
        List<Attendance> list = attendanceMapper.selectByExample(example);
        
        Map<String, Object> statistics = new HashMap<>();
        int normalCount = 0;
        int lateCount = 0;
        int earlyCount = 0;
        int absentCount = 0;
        int leaveCount = 0;
        BigDecimal totalWorkHours = BigDecimal.ZERO;
        
        for (Attendance att : list) {
            if (att.getStatus() != null) {
                switch (att.getStatus()) {
                    case 1:
                        normalCount++;
                        break;
                    case 2:
                        lateCount++;
                        break;
                    case 3:
                        earlyCount++;
                        break;
                    case 4:
                        absentCount++;
                        break;
                    case 5:
                        leaveCount++;
                        break;
                }
            }
            if (att.getWorkHours() != null) {
                totalWorkHours = totalWorkHours.add(att.getWorkHours());
            }
        }
        
        statistics.put("totalDays", list.size());
        statistics.put("normalCount", normalCount);
        statistics.put("lateCount", lateCount);
        statistics.put("earlyCount", earlyCount);
        statistics.put("absentCount", absentCount);
        statistics.put("leaveCount", leaveCount);
        statistics.put("totalWorkHours", totalWorkHours);
        
        return R.createBySuccess(statistics);
    }

    @Override
    public R<AttendanceRule> getActiveRule() {
        AttendanceRule rule = getActiveAttendanceRule();
        if (rule == null) {
            return R.createByErrorMessage("未配置考勤规则");
        }
        return R.createBySuccess(rule);
    }

    @Override
    public R<List<AttendanceRule>> getAllRules() {
        Example example = new Example(AttendanceRule.class);
        example.setOrderByClause("create_time DESC");
        List<AttendanceRule> list = attendanceRuleMapper.selectByExample(example);
        return R.createBySuccess(list);
    }

    @Override
    public R<String> addRule(AttendanceRule rule) {
        if (rule == null) {
            return R.createByErrorMessage("添加失败");
        }
        
        // 如果没有设置状态，默认为启用
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        
        rule.setCreateTime(LocalDateTime.now());
        rule.setUpdateTime(LocalDateTime.now());
        
        int resultCount = attendanceRuleMapper.insertSelective(rule);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> updateRule(AttendanceRule rule) {
        if (rule.getRuleId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        AttendanceRule record = attendanceRuleMapper.selectByPrimaryKey(rule.getRuleId());
        if (record == null) {
            return R.createByErrorMessage("考勤规则不存在");
        }
        
        rule.setUpdateTime(LocalDateTime.now());
        int resultCount = attendanceRuleMapper.updateByPrimaryKeySelective(rule);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> deleteRule(long id) {
        AttendanceRule rule = attendanceRuleMapper.selectByPrimaryKey(id);
        if (rule == null) {
            return R.createByErrorMessage("考勤规则不存在");
        }
        
        int resultCount = attendanceRuleMapper.deleteByPrimaryKey(id);
        if (resultCount == 0) {
            return R.createByErrorMessage("删除失败");
        }
        return R.createBySuccess();
    }

    /**
     * 获取今天的考勤记录
     */
    private Attendance getTodayAttendanceRecord(Long employeeId, LocalDate date) {
        Example example = new Example(Attendance.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("employeeId", employeeId);
        criteria.andEqualTo("attendanceDate", date);
        criteria.andEqualTo("deleted", 0);
        List<Attendance> list = attendanceMapper.selectByExample(example);
        return list != null && !list.isEmpty() ? list.get(0) : null;
    }

    /**
     * 获取当前启用的考勤规则
     */
    private AttendanceRule getActiveAttendanceRule() {
        Example example = new Example(AttendanceRule.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("status", 1);
        example.setOrderByClause("create_time DESC");
        List<AttendanceRule> list = attendanceRuleMapper.selectByExample(example);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 计算工作时长（小时）
     */
    private BigDecimal calculateWorkHours(LocalDateTime checkIn, LocalDateTime checkOut) {
        if (checkIn == null || checkOut == null) {
            return BigDecimal.ZERO;
        }
        long minutes = ChronoUnit.MINUTES.between(checkIn, checkOut);
        return BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }
}
