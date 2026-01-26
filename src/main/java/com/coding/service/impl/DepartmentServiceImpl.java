package com.coding.service.impl;

import com.coding.entity.Department;
import com.coding.mapper.DepartmentMapper;
import com.coding.service.IDepartmentService;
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
 * 部门表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Slf4j
@AllArgsConstructor
@Service
public class DepartmentServiceImpl implements IDepartmentService {

    private final DepartmentMapper departmentMapper;

    @Override
    public PageResult<Department> page(Long parentId, Integer status, String name, @Validated RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(Department.class) + " desc");

        Example example = new Example(Department.class);
        Example.Criteria criteria = example.createCriteria();
        
        // 逻辑删除条件
        criteria.andEqualTo("deleted", 0);
        
        // 父部门筛选
        if (parentId != null) {
            criteria.andEqualTo("parentId", parentId);
        }
        
        // 状态筛选
        if (status != null) {
            criteria.andEqualTo("status", status);
        }
        
        // 部门名称模糊查询
        if (StringUtils.hasText(name)) {
            criteria.andLike("departmentName", "%" + name + "%");
        }

        List<Department> list = departmentMapper.selectByExample(example);
        PageInfo<Department> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<List<Department>> listAll() {
        Example example = new Example(Department.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("deleted", 0);
        criteria.andEqualTo("status", 1); // 只返回启用的部门
        
        // 按排序号排序
        example.setOrderByClause("sort_order ASC, department_id ASC");
        
        List<Department> list = departmentMapper.selectByExample(example);
        return R.createBySuccess(list);
    }

    @Override
    public R<String> add(Department department) {
        if (department == null) {
            return R.createByErrorMessage("添加失败");
        }
        
        // 检查部门编码是否已存在
        Department existDepartment = departmentMapper.selectOne(
            new Department().setDepartmentCode(department.getDepartmentCode()).setDeleted(0));
        if (existDepartment != null) {
            return R.createByErrorMessage("部门编码已存在");
        }
        
        // 如果没有设置父部门ID，默认为0（顶级部门）
        if (department.getParentId() == null) {
            department.setParentId(0L);
        }
        
        // 如果没有设置状态，默认为启用
        if (department.getStatus() == null) {
            department.setStatus(1);
        }
        
        // 如果没有设置排序号，默认为0
        if (department.getSortOrder() == null) {
            department.setSortOrder(0);
        }
        
        department.setCreateTime(LocalDateTime.now());
        department.setUpdateTime(LocalDateTime.now());
        department.setDeleted(0);
        
        int resultCount = departmentMapper.insertSelective(department);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> delete(long id) {
        Department department = departmentMapper.selectByPrimaryKey(id);
        if (department == null || department.getDeleted() == 1) {
            return R.createByErrorMessage("部门不存在");
        }
        
        // 检查是否有子部门
        Example example = new Example(Department.class);
        Example.Criteria criteria = example.createCriteria();
        criteria.andEqualTo("parentId", id);
        criteria.andEqualTo("deleted", 0);
        List<Department> children = departmentMapper.selectByExample(example);
        if (children != null && !children.isEmpty()) {
            return R.createByErrorMessage("该部门下存在子部门，无法删除");
        }
        
        // 逻辑删除
        department.setDeleted(1);
        department.setUpdateTime(LocalDateTime.now());
        int resultCount = departmentMapper.updateByPrimaryKeySelective(department);
        if (resultCount == 0) {
            return R.createByErrorMessage("删除失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> update(Department department) {
        if (department.getDepartmentId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        Department record = departmentMapper.selectByPrimaryKey(department.getDepartmentId());
        if (record == null || record.getDeleted() == 1) {
            return R.createByErrorMessage("部门不存在");
        }
        
        // 如果修改了部门编码，检查是否重复
        if (StringUtils.hasText(department.getDepartmentCode()) && 
            !department.getDepartmentCode().equals(record.getDepartmentCode())) {
            Department existDepartment = departmentMapper.selectOne(
                new Department().setDepartmentCode(department.getDepartmentCode()).setDeleted(0));
            if (existDepartment != null && !existDepartment.getDepartmentId().equals(department.getDepartmentId())) {
                return R.createByErrorMessage("部门编码已存在");
            }
        }
        
        // 检查父部门是否会造成循环引用
        if (department.getParentId() != null && !department.getParentId().equals(0L)) {
            if (department.getParentId().equals(department.getDepartmentId())) {
                return R.createByErrorMessage("不能将部门设置为自己的父部门");
            }
            // 检查父部门是否存在
            Department parent = departmentMapper.selectByPrimaryKey(department.getParentId());
            if (parent == null || parent.getDeleted() == 1) {
                return R.createByErrorMessage("父部门不存在");
            }
        }
        
        department.setUpdateTime(LocalDateTime.now());
        int resultCount = departmentMapper.updateByPrimaryKeySelective(department);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<Department> findById(long id) {
        Department department = departmentMapper.selectByPrimaryKey(id);
        if (department == null || department.getDeleted() == 1) {
            return R.createByErrorMessage("部门不存在");
        }
        return R.createBySuccess(department);
    }

    @Override
    public R<Boolean> checkDepartmentCode(String departmentCode, Long excludeId) {
        if (!StringUtils.hasText(departmentCode)) {
            return R.createBySuccess(false);
        }
        
        Department query = new Department();
        query.setDepartmentCode(departmentCode);
        query.setDeleted(0);
        Department existDepartment = departmentMapper.selectOne(query);
        
        if (existDepartment == null) {
            return R.createBySuccess(true); // 可用
        }
        
        // 如果提供了 excludeId，且是同一个部门，则可用
        if (excludeId != null && existDepartment.getDepartmentId().equals(excludeId)) {
            return R.createBySuccess(true);
        }
        
        return R.createBySuccess(false); // 不可用
    }
}
