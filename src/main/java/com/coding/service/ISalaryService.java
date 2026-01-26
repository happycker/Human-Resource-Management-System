package com.coding.service;

import com.coding.entity.Salary;
import com.coding.entity.SalaryDetail;
import com.coding.utils.R;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 薪资记录表 服务类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
public interface ISalaryService {

    /**
     * 分页查询薪资记录
     * @param employeeId 员工ID（可选）
     * @param salaryMonth 薪资月份（可选，格式：YYYY-MM）
     * @param status 状态（可选，1-待发放，2-已发放，3-已取消）
     * @param param 分页参数
     * @return 分页结果
     */
    PageResult<Salary> page(Long employeeId, String salaryMonth, Integer status, @Validated RequestPage param);

    /**
     * 新增薪资记录
     */
    R<String> add(Salary salary);

    /**
     * 更新薪资记录
     */
    R<String> update(Salary salary);

    /**
     * 删除薪资记录（逻辑删除）
     */
    R<String> delete(long id);

    /**
     * 根据主键 id 查询
     */
    R<Salary> findById(long id);

    /**
     * 生成薪资记录（自动计算）
     * @param employeeId 员工ID
     * @param salaryMonth 薪资月份（格式：YYYY-MM）
     * @return 结果
     */
    R<Salary> generateSalary(Long employeeId, String salaryMonth);

    /**
     * 批量生成薪资记录
     * @param salaryMonth 薪资月份（格式：YYYY-MM）
     * @param departmentId 部门ID（可选，不传则生成所有员工）
     * @return 结果
     */
    R<String> batchGenerateSalary(String salaryMonth, Long departmentId);

    /**
     * 发放薪资（标记为已发放）
     * @param id 薪资记录ID
     * @param payDate 发放日期
     * @return 结果
     */
    R<String> paySalary(long id, java.time.LocalDate payDate);

    /**
     * 批量发放薪资
     * @param ids 薪资记录ID列表
     * @param payDate 发放日期
     * @return 结果
     */
    R<String> batchPaySalary(List<Long> ids, java.time.LocalDate payDate);

    /**
     * 获取薪资明细列表
     * @param salaryId 薪资记录ID
     * @return 明细列表
     */
    R<List<SalaryDetail>> getDetails(Long salaryId);

    /**
     * 保存薪资明细
     * @param salaryId 薪资记录ID
     * @param details 明细列表
     * @return 结果
     */
    R<String> saveDetails(Long salaryId, List<SalaryDetail> details);

    /**
     * 获取薪资统计
     * @param salaryMonth 薪资月份（可选）
     * @param departmentId 部门ID（可选）
     * @return 统计信息
     */
    R<Map<String, Object>> getStatistics(String salaryMonth, Long departmentId);
}
