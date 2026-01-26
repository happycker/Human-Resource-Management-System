package com.coding.service.impl;

import com.coding.entity.Attendance;
import com.coding.entity.Employee;
import com.coding.entity.Salary;
import com.coding.entity.SalaryDetail;
import com.coding.mapper.AttendanceMapper;
import com.coding.mapper.EmployeeMapper;
import com.coding.mapper.SalaryDetailMapper;
import com.coding.mapper.SalaryMapper;
import com.coding.service.ISalaryService;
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
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 薪资记录表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Slf4j
@AllArgsConstructor
@Service
public class SalaryServiceImpl implements ISalaryService {

    private final SalaryMapper salaryMapper;
    private final SalaryDetailMapper salaryDetailMapper;
    private final EmployeeMapper employeeMapper;
    private final AttendanceMapper attendanceMapper;

    @Override
    public PageResult<Salary> page(Long employeeId, String salaryMonth, Integer status, @Validated RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(Salary.class) + " desc");

        Example example = new Example(Salary.class);
        Example.Criteria criteria = example.createCriteria();
        
        // 逻辑删除条件
        criteria.andEqualTo("deleted", 0);
        
        // 员工筛选
        if (employeeId != null) {
            criteria.andEqualTo("employeeId", employeeId);
        }
        
        // 月份筛选
        if (StringUtils.hasText(salaryMonth)) {
            criteria.andEqualTo("salaryMonth", salaryMonth);
        }
        
        // 状态筛选
        if (status != null) {
            criteria.andEqualTo("status", status);
        }

        List<Salary> list = salaryMapper.selectByExample(example);
        PageInfo<Salary> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<String> add(Salary salary) {
        if (salary == null) {
            return R.createByErrorMessage("添加失败");
        }
        
        // 检查该员工该月份是否已有薪资记录
        Example example = new Example(Salary.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("employeeId", salary.getEmployeeId());
        criteria.andEqualTo("salaryMonth", salary.getSalaryMonth());
        criteria.andEqualTo("deleted", 0);
        List<Salary> existList = salaryMapper.selectByExample(example);
        if (existList != null && !existList.isEmpty()) {
            return R.createByErrorMessage("该员工该月份已有薪资记录");
        }
        
        // 计算应发总额和实发金额
        calculateSalaryAmounts(salary);
        
        // 如果没有设置状态，默认为待发放
        if (salary.getStatus() == null) {
            salary.setStatus(1);
        }
        
        salary.setCreateTime(LocalDateTime.now());
        salary.setUpdateTime(LocalDateTime.now());
        salary.setDeleted(0);
        
        int resultCount = salaryMapper.insertSelective(salary);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }
        
        // 生成薪资明细
        generateSalaryDetails(salary.getSalaryId(), salary);
        
        return R.createBySuccess();
    }

    @Override
    public R<String> update(Salary salary) {
        if (salary.getSalaryId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        Salary record = salaryMapper.selectByPrimaryKey(salary.getSalaryId());
        if (record == null || record.getDeleted() == 1) {
            return R.createByErrorMessage("薪资记录不存在");
        }
        
        // 重新计算应发总额和实发金额
        calculateSalaryAmounts(salary);
        
        salary.setUpdateTime(LocalDateTime.now());
        int resultCount = salaryMapper.updateByPrimaryKeySelective(salary);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        
        // 更新薪资明细
        generateSalaryDetails(salary.getSalaryId(), salary);
        
        return R.createBySuccess();
    }

    @Override
    public R<String> delete(long id) {
        Salary salary = salaryMapper.selectByPrimaryKey(id);
        if (salary == null || salary.getDeleted() == 1) {
            return R.createByErrorMessage("薪资记录不存在");
        }
        
        // 逻辑删除
        salary.setDeleted(1);
        salary.setUpdateTime(LocalDateTime.now());
        int resultCount = salaryMapper.updateByPrimaryKeySelective(salary);
        if (resultCount == 0) {
            return R.createByErrorMessage("删除失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<Salary> findById(long id) {
        Salary salary = salaryMapper.selectByPrimaryKey(id);
        if (salary == null || salary.getDeleted() == 1) {
            return R.createByErrorMessage("薪资记录不存在");
        }
        return R.createBySuccess(salary);
    }

    @Override
    public R<Salary> generateSalary(Long employeeId, String salaryMonth) {
        // 检查是否已有记录
        Example example = new Example(Salary.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("employeeId", employeeId);
        criteria.andEqualTo("salaryMonth", salaryMonth);
        criteria.andEqualTo("deleted", 0);
        List<Salary> existList = salaryMapper.selectByExample(example);
        if (existList != null && !existList.isEmpty()) {
            return R.createByErrorMessage("该员工该月份已有薪资记录");
        }
        
        // 获取员工信息
        Employee employee = employeeMapper.selectByPrimaryKey(employeeId);
        if (employee == null || employee.getDeleted() == 1) {
            return R.createByErrorMessage("员工不存在");
        }
        
        // 创建薪资记录
        Salary salary = new Salary();
        salary.setEmployeeId(employeeId);
        salary.setSalaryMonth(salaryMonth);
        
        // 基本工资（从员工档案获取）
        salary.setBaseSalary(employee.getSalary() != null ? employee.getSalary() : BigDecimal.ZERO);
        
        // 绩效奖金（默认0，需要手动输入）
        salary.setPerformanceBonus(BigDecimal.ZERO);
        
        // 计算加班费（根据考勤记录）
        BigDecimal overtimePay = calculateOvertimePay(employeeId, salaryMonth);
        salary.setOvertimePay(overtimePay);
        
        // 津贴补贴（默认0）
        salary.setAllowance(BigDecimal.ZERO);
        
        // 计算扣款（根据考勤异常）
        BigDecimal deduction = calculateDeduction(employeeId, salaryMonth);
        salary.setDeduction(deduction);
        
        // 社保和公积金（简化处理，按基本工资的10%计算）
        BigDecimal socialInsurance = salary.getBaseSalary().multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal housingFund = salary.getBaseSalary().multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        salary.setSocialInsurance(socialInsurance);
        salary.setHousingFund(housingFund);
        
        // 计算应发总额
        BigDecimal totalAmount = salary.getBaseSalary()
            .add(salary.getPerformanceBonus())
            .add(salary.getOvertimePay())
            .add(salary.getAllowance());
        salary.setTotalAmount(totalAmount);
        
        // 计算个人所得税（简化处理，超过5000的部分按10%计算）
        BigDecimal taxableIncome = totalAmount.subtract(socialInsurance).subtract(housingFund).subtract(new BigDecimal("5000"));
        BigDecimal tax = BigDecimal.ZERO;
        if (taxableIncome.compareTo(BigDecimal.ZERO) > 0) {
            tax = taxableIncome.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        }
        salary.setTax(tax);
        
        // 计算实发金额
        BigDecimal actualAmount = totalAmount
            .subtract(salary.getDeduction())
            .subtract(salary.getTax())
            .subtract(salary.getSocialInsurance())
            .subtract(salary.getHousingFund());
        salary.setActualAmount(actualAmount.max(BigDecimal.ZERO));
        
        salary.setStatus(1); // 待发放
        salary.setCreateTime(LocalDateTime.now());
        salary.setUpdateTime(LocalDateTime.now());
        salary.setDeleted(0);
        
        int resultCount = salaryMapper.insertSelective(salary);
        if (resultCount == 0) {
            return R.createByErrorMessage("生成失败");
        }
        
        // 生成薪资明细
        generateSalaryDetails(salary.getSalaryId(), salary);
        
        return R.createBySuccess(salary);
    }

    @Override
    public R<String> batchGenerateSalary(String salaryMonth, Long departmentId) {
        // 获取员工列表
        Employee query = new Employee();
        query.setDeleted(0);
        query.setStatus(1); // 在职
        if (departmentId != null) {
            query.setDepartmentId(departmentId);
        }
        List<Employee> employees = employeeMapper.select(query);
        
        int successCount = 0;
        int failCount = 0;
        
        for (Employee employee : employees) {
            R<Salary> result = generateSalary(employee.getEmployeeId(), salaryMonth);
            if (result.getStatus() == 0) {
                successCount++;
            } else {
                failCount++;
                log.warn("生成员工 {} 的薪资失败: {}", employee.getName(), result.getMsg());
            }
        }
        
        return R.createBySuccess(String.format("批量生成完成，成功：%d 条，失败：%d 条", successCount, failCount));
    }

    @Override
    public R<String> paySalary(long id, LocalDate payDate) {
        Salary salary = salaryMapper.selectByPrimaryKey(id);
        if (salary == null || salary.getDeleted() == 1) {
            return R.createByErrorMessage("薪资记录不存在");
        }
        
        if (salary.getStatus() == 2) {
            return R.createByErrorMessage("该薪资已发放");
        }
        
        salary.setStatus(2); // 已发放
        salary.setPayDate(payDate);
        salary.setUpdateTime(LocalDateTime.now());
        
        int resultCount = salaryMapper.updateByPrimaryKeySelective(salary);
        if (resultCount == 0) {
            return R.createByErrorMessage("发放失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> batchPaySalary(List<Long> ids, LocalDate payDate) {
        int successCount = 0;
        int failCount = 0;
        
        for (Long id : ids) {
            R<String> result = paySalary(id, payDate);
            if (result.getStatus() == 0) {
                successCount++;
            } else {
                failCount++;
            }
        }
        
        return R.createBySuccess(String.format("批量发放完成，成功：%d 条，失败：%d 条", successCount, failCount));
    }

    @Override
    public R<List<SalaryDetail>> getDetails(Long salaryId) {
        Example example = new Example(SalaryDetail.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("salaryId", salaryId);
        example.setOrderByClause("item_type ASC, detail_id ASC");
        List<SalaryDetail> list = salaryDetailMapper.selectByExample(example);
        return R.createBySuccess(list);
    }

    @Override
    public R<String> saveDetails(Long salaryId, List<SalaryDetail> details) {
        // 删除原有明细
        Example example = new Example(SalaryDetail.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("salaryId", salaryId);
        salaryDetailMapper.deleteByExample(example);
        
        // 插入新明细
        if (details != null && !details.isEmpty()) {
            for (SalaryDetail detail : details) {
                detail.setSalaryId(salaryId);
                detail.setCreateTime(LocalDateTime.now());
                salaryDetailMapper.insertSelective(detail);
            }
        }
        
        return R.createBySuccess();
    }

    @Override
    public R<Map<String, Object>> getStatistics(String salaryMonth, Long departmentId) {
        Example example = new Example(Salary.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("deleted", 0);
        
        if (StringUtils.hasText(salaryMonth)) {
            criteria.andEqualTo("salaryMonth", salaryMonth);
        }
        
        List<Salary> list = salaryMapper.selectByExample(example);
        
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
                .filter(s -> employeeIds.contains(s.getEmployeeId()))
                .collect(java.util.stream.Collectors.toList());
        }
        
        Map<String, Object> statistics = new HashMap<>();
        BigDecimal totalBaseSalary = BigDecimal.ZERO;
        BigDecimal totalPerformanceBonus = BigDecimal.ZERO;
        BigDecimal totalOvertimePay = BigDecimal.ZERO;
        BigDecimal totalAllowance = BigDecimal.ZERO;
        BigDecimal totalDeduction = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        BigDecimal totalSocialInsurance = BigDecimal.ZERO;
        BigDecimal totalHousingFund = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalActualAmount = BigDecimal.ZERO;
        
        for (Salary salary : list) {
            if (salary.getBaseSalary() != null) {
                totalBaseSalary = totalBaseSalary.add(salary.getBaseSalary());
            }
            if (salary.getPerformanceBonus() != null) {
                totalPerformanceBonus = totalPerformanceBonus.add(salary.getPerformanceBonus());
            }
            if (salary.getOvertimePay() != null) {
                totalOvertimePay = totalOvertimePay.add(salary.getOvertimePay());
            }
            if (salary.getAllowance() != null) {
                totalAllowance = totalAllowance.add(salary.getAllowance());
            }
            if (salary.getDeduction() != null) {
                totalDeduction = totalDeduction.add(salary.getDeduction());
            }
            if (salary.getTax() != null) {
                totalTax = totalTax.add(salary.getTax());
            }
            if (salary.getSocialInsurance() != null) {
                totalSocialInsurance = totalSocialInsurance.add(salary.getSocialInsurance());
            }
            if (salary.getHousingFund() != null) {
                totalHousingFund = totalHousingFund.add(salary.getHousingFund());
            }
            if (salary.getTotalAmount() != null) {
                totalAmount = totalAmount.add(salary.getTotalAmount());
            }
            if (salary.getActualAmount() != null) {
                totalActualAmount = totalActualAmount.add(salary.getActualAmount());
            }
        }
        
        statistics.put("totalCount", list.size());
        statistics.put("totalBaseSalary", totalBaseSalary);
        statistics.put("totalPerformanceBonus", totalPerformanceBonus);
        statistics.put("totalOvertimePay", totalOvertimePay);
        statistics.put("totalAllowance", totalAllowance);
        statistics.put("totalDeduction", totalDeduction);
        statistics.put("totalTax", totalTax);
        statistics.put("totalSocialInsurance", totalSocialInsurance);
        statistics.put("totalHousingFund", totalHousingFund);
        statistics.put("totalAmount", totalAmount);
        statistics.put("totalActualAmount", totalActualAmount);
        
        return R.createBySuccess(statistics);
    }

    /**
     * 计算应发总额和实发金额
     */
    private void calculateSalaryAmounts(Salary salary) {
        // 应发总额 = 基本工资 + 绩效奖金 + 加班费 + 津贴
        BigDecimal totalAmount = (salary.getBaseSalary() != null ? salary.getBaseSalary() : BigDecimal.ZERO)
            .add(salary.getPerformanceBonus() != null ? salary.getPerformanceBonus() : BigDecimal.ZERO)
            .add(salary.getOvertimePay() != null ? salary.getOvertimePay() : BigDecimal.ZERO)
            .add(salary.getAllowance() != null ? salary.getAllowance() : BigDecimal.ZERO);
        salary.setTotalAmount(totalAmount);
        
        // 实发金额 = 应发总额 - 扣款 - 个人所得税 - 社保 - 公积金
        BigDecimal actualAmount = totalAmount
            .subtract(salary.getDeduction() != null ? salary.getDeduction() : BigDecimal.ZERO)
            .subtract(salary.getTax() != null ? salary.getTax() : BigDecimal.ZERO)
            .subtract(salary.getSocialInsurance() != null ? salary.getSocialInsurance() : BigDecimal.ZERO)
            .subtract(salary.getHousingFund() != null ? salary.getHousingFund() : BigDecimal.ZERO);
        salary.setActualAmount(actualAmount.max(BigDecimal.ZERO));
    }

    /**
     * 计算加班费（简化处理，根据考勤记录中工作时长超过8小时的部分计算）
     */
    private BigDecimal calculateOvertimePay(Long employeeId, String salaryMonth) {
        try {
            YearMonth yearMonth = YearMonth.parse(salaryMonth);
            LocalDate startDate = yearMonth.atDay(1);
            LocalDate endDate = yearMonth.atEndOfMonth();
            
            Example example = new Example(Attendance.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("employeeId", employeeId);
            criteria.andGreaterThanOrEqualTo("attendanceDate", startDate);
            criteria.andLessThanOrEqualTo("attendanceDate", endDate);
            criteria.andEqualTo("deleted", 0);
            List<Attendance> attendances = attendanceMapper.selectByExample(example);
            
            BigDecimal totalOvertimeHours = BigDecimal.ZERO;
            BigDecimal standardWorkHours = new BigDecimal("8"); // 标准工作时长
            
            for (Attendance att : attendances) {
                if (att.getWorkHours() != null && att.getWorkHours().compareTo(standardWorkHours) > 0) {
                    BigDecimal overtimeHours = att.getWorkHours().subtract(standardWorkHours);
                    totalOvertimeHours = totalOvertimeHours.add(overtimeHours);
                }
            }
            
            // 简化处理：每小时加班费 = 基本工资 / 22 / 8 * 1.5
            // 这里需要获取员工基本工资，简化处理，假设每小时50元
            BigDecimal hourlyRate = new BigDecimal("50");
            BigDecimal overtimePay = totalOvertimeHours.multiply(hourlyRate).multiply(new BigDecimal("1.5"))
                .setScale(2, RoundingMode.HALF_UP);
            
            return overtimePay;
        } catch (Exception e) {
            log.error("计算加班费失败", e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 计算扣款（根据考勤异常：迟到、早退、缺勤）
     */
    private BigDecimal calculateDeduction(Long employeeId, String salaryMonth) {
        try {
            YearMonth yearMonth = YearMonth.parse(salaryMonth);
            LocalDate startDate = yearMonth.atDay(1);
            LocalDate endDate = yearMonth.atEndOfMonth();
            
            Example example = new Example(Attendance.class);
            Example.Criteria criteria = example.createCriteria();
            criteria.andEqualTo("employeeId", employeeId);
            criteria.andGreaterThanOrEqualTo("attendanceDate", startDate);
            criteria.andLessThanOrEqualTo("attendanceDate", endDate);
            criteria.andEqualTo("deleted", 0);
            List<Attendance> attendances = attendanceMapper.selectByExample(example);
            
            BigDecimal deduction = BigDecimal.ZERO;
            // 简化处理：迟到/早退每次扣10元，缺勤每天扣100元
            for (Attendance att : attendances) {
                if (att.getStatus() != null) {
                    switch (att.getStatus()) {
                        case 2: // 迟到
                        case 3: // 早退
                            deduction = deduction.add(new BigDecimal("10"));
                            break;
                        case 4: // 缺勤
                            deduction = deduction.add(new BigDecimal("100"));
                            break;
                    }
                }
            }
            
            return deduction;
        } catch (Exception e) {
            log.error("计算扣款失败", e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 生成薪资明细
     */
    private void generateSalaryDetails(Long salaryId, Salary salary) {
        // 删除原有明细
        Example example = new Example(SalaryDetail.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("salaryId", salaryId);
        salaryDetailMapper.deleteByExample(example);
        
        List<SalaryDetail> details = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        // 收入项
        if (salary.getBaseSalary() != null && salary.getBaseSalary().compareTo(BigDecimal.ZERO) > 0) {
            SalaryDetail detail = new SalaryDetail();
            detail.setSalaryId(salaryId);
            detail.setItemType(1); // 收入
            detail.setItemName("基本工资");
            detail.setAmount(salary.getBaseSalary());
            detail.setCreateTime(now);
            details.add(detail);
        }
        
        if (salary.getPerformanceBonus() != null && salary.getPerformanceBonus().compareTo(BigDecimal.ZERO) > 0) {
            SalaryDetail detail = new SalaryDetail();
            detail.setSalaryId(salaryId);
            detail.setItemType(1); // 收入
            detail.setItemName("绩效奖金");
            detail.setAmount(salary.getPerformanceBonus());
            detail.setCreateTime(now);
            details.add(detail);
        }
        
        if (salary.getOvertimePay() != null && salary.getOvertimePay().compareTo(BigDecimal.ZERO) > 0) {
            SalaryDetail detail = new SalaryDetail();
            detail.setSalaryId(salaryId);
            detail.setItemType(1); // 收入
            detail.setItemName("加班费");
            detail.setAmount(salary.getOvertimePay());
            detail.setCreateTime(now);
            details.add(detail);
        }
        
        if (salary.getAllowance() != null && salary.getAllowance().compareTo(BigDecimal.ZERO) > 0) {
            SalaryDetail detail = new SalaryDetail();
            detail.setSalaryId(salaryId);
            detail.setItemType(1); // 收入
            detail.setItemName("津贴补贴");
            detail.setAmount(salary.getAllowance());
            detail.setCreateTime(now);
            details.add(detail);
        }
        
        // 支出项
        if (salary.getDeduction() != null && salary.getDeduction().compareTo(BigDecimal.ZERO) > 0) {
            SalaryDetail detail = new SalaryDetail();
            detail.setSalaryId(salaryId);
            detail.setItemType(2); // 支出
            detail.setItemName("扣款");
            detail.setAmount(salary.getDeduction());
            detail.setCreateTime(now);
            details.add(detail);
        }
        
        if (salary.getTax() != null && salary.getTax().compareTo(BigDecimal.ZERO) > 0) {
            SalaryDetail detail = new SalaryDetail();
            detail.setSalaryId(salaryId);
            detail.setItemType(2); // 支出
            detail.setItemName("个人所得税");
            detail.setAmount(salary.getTax());
            detail.setCreateTime(now);
            details.add(detail);
        }
        
        if (salary.getSocialInsurance() != null && salary.getSocialInsurance().compareTo(BigDecimal.ZERO) > 0) {
            SalaryDetail detail = new SalaryDetail();
            detail.setSalaryId(salaryId);
            detail.setItemType(2); // 支出
            detail.setItemName("社保扣款");
            detail.setAmount(salary.getSocialInsurance());
            detail.setCreateTime(now);
            details.add(detail);
        }
        
        if (salary.getHousingFund() != null && salary.getHousingFund().compareTo(BigDecimal.ZERO) > 0) {
            SalaryDetail detail = new SalaryDetail();
            detail.setSalaryId(salaryId);
            detail.setItemType(2); // 支出
            detail.setItemName("公积金扣款");
            detail.setAmount(salary.getHousingFund());
            detail.setCreateTime(now);
            details.add(detail);
        }
        
        // 插入明细
        for (SalaryDetail detail : details) {
            salaryDetailMapper.insertSelective(detail);
        }
    }
}
