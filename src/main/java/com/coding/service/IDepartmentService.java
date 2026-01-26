package com.coding.service;

import com.coding.entity.Department;
import com.coding.entity.Employee;
import com.coding.utils.R;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import com.coding.vo.DepartmentTreeVO;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * <p>
 * 部门表 服务类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
public interface IDepartmentService {

    /**
     * 分页查询部门列表
     * @param parentId 父部门ID（可选）
     * @param status 状态（可选，1-启用，0-禁用）
     * @param name 部门名称（可选，模糊查询）
     * @param param 分页参数
     * @return 分页结果
     */
    PageResult<Department> page(Long parentId, Integer status, String name, @Validated RequestPage param);

    /**
     * 获取所有启用的部门列表（不分页，用于下拉框）
     * @return 部门列表
     */
    R<List<Department>> listAll();

    /**
     * 新增部门
     */
    R<String> add(Department department);

    /**
     * 更新部门信息
     */
    R<String> update(Department department);

    /**
     * 删除部门（逻辑删除）
     */
    R<String> delete(long id);

    /**
     * 根据主键 id 查询
     */
    R<Department> findById(long id);

    /**
     * 检查部门编码是否已存在
     */
    R<Boolean> checkDepartmentCode(String departmentCode, Long excludeId);

    /**
     * 获取部门树形结构
     * @return 部门树形结构列表
     */
    R<List<DepartmentTreeVO>> getTree();

    /**
     * 获取部门员工列表
     * @param departmentId 部门ID
     * @return 员工列表
     */
    R<List<Employee>> getEmployees(Long departmentId);

    /**
     * 获取部门人员统计（包括子部门）
     * @param departmentId 部门ID
     * @return 人员总数
     */
    R<Integer> getEmployeeCount(Long departmentId);
}
