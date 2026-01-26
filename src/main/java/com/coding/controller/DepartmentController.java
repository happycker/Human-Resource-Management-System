package com.coding.controller;

import com.coding.entity.Department;
import com.coding.entity.Employee;
import com.coding.utils.R;
import com.coding.vo.DepartmentTreeVO;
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
import com.coding.service.IDepartmentService;
import io.swagger.annotations.ApiParam;

import java.util.List;
import javax.validation.Valid;

/**
 * <p>
 * 部门表 前端控制器
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Slf4j
@Api(tags = "部门管理")
@RequestMapping(Const.API + "department")
@RequiredArgsConstructor
@RestController
public class DepartmentController {

    private final IDepartmentService departmentService;

    @ApiOperation("分页查询部门列表")
    @GetMapping("page")
    public PageResult<Department> page(
            @RequestParam(required = false) Long parentId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String name,
            @Validated RequestPage param) {
        return departmentService.page(parentId, status, name, param);
    }

    @ApiOperation("获取所有启用的部门列表（用于下拉框）")
    @GetMapping("list")
    public R<List<Department>> listAll() {
        return departmentService.listAll();
    }

    /**
     * 新增部门
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("新增部门")
    @PostMapping("add")
    public R<String> add(@RequestBody @Validated Department department) {
        return departmentService.add(department);
    }

    /**
     * 删除部门
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("删除部门")
    @GetMapping("delete")
    public R<String> delete(@RequestParam long id) {
        return departmentService.delete(id);
    }

    /**
     * 更新部门信息
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("根据主键更新部门信息")
    @PostMapping("update")
    public R<String> update(@RequestBody @Valid Department department) {
        if (department.getDepartmentId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        return departmentService.update(department);
    }

    /**
     * 查询 根据主键 id 查询
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("查询部门详情")
    @GetMapping("detail")
    public R<Department> findById(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return departmentService.findById(id);
    }

    /**
     * 检查部门编码是否可用
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("检查部门编码是否可用")
    @GetMapping("check-department-code")
    public R<Boolean> checkDepartmentCode(
            @RequestParam String departmentCode,
            @RequestParam(required = false) Long excludeId) {
        return departmentService.checkDepartmentCode(departmentCode, excludeId);
    }

    @ApiOperation("获取部门树形结构")
    @GetMapping("tree")
    public R<List<DepartmentTreeVO>> getTree() {
        return departmentService.getTree();
    }

    @ApiOperation("获取部门员工列表")
    @GetMapping("employees")
    public R<List<Employee>> getEmployees(@RequestParam Long departmentId) {
        return departmentService.getEmployees(departmentId);
    }

    @ApiOperation("获取部门人员统计")
    @GetMapping("employee-count")
    public R<Integer> getEmployeeCount(@RequestParam Long departmentId) {
        return departmentService.getEmployeeCount(departmentId);
    }
}
