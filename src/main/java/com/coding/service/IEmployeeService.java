package com.coding.service;

import com.coding.entity.Employee;
import com.coding.utils.R;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import org.springframework.validation.annotation.Validated;

/**
 * <p>
 * 员工表 服务类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
public interface IEmployeeService {

    /**
     * 分页查询员工列表
     * @param departmentId 部门ID（可选）
     * @param status 状态（可选，1-在职，2-离职，3-试用期）
     * @param name 姓名（可选，模糊查询）
     * @param employeeNo 员工编号（可选，模糊查询）
     * @param param 分页参数
     * @return 分页结果
     */
    PageResult<Employee> page(Long departmentId, Integer status, String name, String employeeNo, @Validated RequestPage param);

    /**
     * 新增员工
     */
    R<String> add(Employee employee);

    /**
     * 更新员工信息
     */
    R<String> update(Employee employee);

    /**
     * 删除员工（逻辑删除）
     */
    R<String> delete(long id);

    /**
     * 根据主键 id 查询
     */
    R<Employee> findById(long id);

    /**
     * 检查员工编号是否已存在
     */
    R<Boolean> checkEmployeeNo(String employeeNo, Long excludeId);
}
