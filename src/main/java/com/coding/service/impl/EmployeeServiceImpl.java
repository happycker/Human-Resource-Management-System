package com.coding.service.impl;

import com.coding.entity.Employee;
import com.coding.mapper.EmployeeMapper;
import com.coding.service.IEmployeeService;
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
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 员工表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Slf4j
@AllArgsConstructor
@Service
public class EmployeeServiceImpl implements IEmployeeService {

    private final EmployeeMapper employeeMapper;

    @Override
    public PageResult<Employee> page(Long departmentId, Integer status, String name, String employeeNo, @Validated RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(Employee.class) + " desc");

        Example example = new Example(Employee.class);
        Example.Criteria criteria = example.createCriteria();
        
        // 逻辑删除条件
        criteria.andEqualTo("deleted", 0);
        
        // 部门筛选
        if (departmentId != null) {
            criteria.andEqualTo("departmentId", departmentId);
        }
        
        // 状态筛选
        if (status != null) {
            criteria.andEqualTo("status", status);
        }
        
        // 姓名模糊查询
        if (StringUtils.hasText(name)) {
            criteria.andLike("name", "%" + name + "%");
        }
        
        // 员工编号模糊查询
        if (StringUtils.hasText(employeeNo)) {
            criteria.andLike("employeeNo", "%" + employeeNo + "%");
        }

        List<Employee> list = employeeMapper.selectByExample(example);
        PageInfo<Employee> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<String> add(Employee employee) {
        if (employee == null) {
            return R.createByErrorMessage("添加失败");
        }
        
        // 检查员工编号是否已存在
        Employee existEmployee = employeeMapper.selectOne(new Employee().setEmployeeNo(employee.getEmployeeNo()).setDeleted(0));
        if (existEmployee != null) {
            return R.createByErrorMessage("员工编号已存在");
        }
        
        employee.setCreateTime(LocalDateTime.now());
        employee.setUpdateTime(LocalDateTime.now());
        employee.setDeleted(0);
        
        int resultCount = employeeMapper.insertSelective(employee);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> delete(long id) {
        Employee employee = employeeMapper.selectByPrimaryKey(id);
        if (employee == null || employee.getDeleted() == 1) {
            return R.createByErrorMessage("员工不存在");
        }
        
        // 逻辑删除
        employee.setDeleted(1);
        employee.setUpdateTime(LocalDateTime.now());
        int resultCount = employeeMapper.updateByPrimaryKeySelective(employee);
        if (resultCount == 0) {
            return R.createByErrorMessage("删除失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> update(Employee employee) {
        if (employee.getEmployeeId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        Employee record = employeeMapper.selectByPrimaryKey(employee.getEmployeeId());
        if (record == null || record.getDeleted() == 1) {
            return R.createByErrorMessage("员工不存在");
        }
        
        // 如果修改了员工编号，检查是否重复
        if (StringUtils.hasText(employee.getEmployeeNo()) && 
            !employee.getEmployeeNo().equals(record.getEmployeeNo())) {
            Employee existEmployee = employeeMapper.selectOne(
                new Employee().setEmployeeNo(employee.getEmployeeNo()).setDeleted(0));
            if (existEmployee != null && !existEmployee.getEmployeeId().equals(employee.getEmployeeId())) {
                return R.createByErrorMessage("员工编号已存在");
            }
        }
        
        employee.setUpdateTime(LocalDateTime.now());
        int resultCount = employeeMapper.updateByPrimaryKeySelective(employee);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<Employee> findById(long id) {
        Employee employee = employeeMapper.selectByPrimaryKey(id);
        if (employee == null || employee.getDeleted() == 1) {
            return R.createByErrorMessage("员工不存在");
        }
        return R.createBySuccess(employee);
    }

    @Override
    public R<Boolean> checkEmployeeNo(String employeeNo, Long excludeId) {
        if (!StringUtils.hasText(employeeNo)) {
            return R.createBySuccess(false);
        }
        
        Employee query = new Employee();
        query.setEmployeeNo(employeeNo);
        query.setDeleted(0);
        Employee existEmployee = employeeMapper.selectOne(query);
        
        if (existEmployee == null) {
            return R.createBySuccess(true); // 可用
        }
        
        // 如果提供了 excludeId，且是同一个员工，则可用
        if (excludeId != null && existEmployee.getEmployeeId().equals(excludeId)) {
            return R.createBySuccess(true);
        }
        
        return R.createBySuccess(false); // 不可用
    }
}
