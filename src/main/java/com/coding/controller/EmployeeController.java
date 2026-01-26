package com.coding.controller;

import com.coding.entity.Employee;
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
import com.coding.service.IEmployeeService;
import io.swagger.annotations.ApiParam;
import javax.validation.Valid;

/**
 * <p>
 * 员工表 前端控制器
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Slf4j
@Api(tags = "员工管理")
@RequestMapping(Const.API + "employee")
@RequiredArgsConstructor
@RestController
public class EmployeeController {

    private final IEmployeeService employeeService;

    @ApiOperation("分页查询员工列表")
    @GetMapping("page")
    public PageResult<Employee> page(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String employeeNo,
            @Validated RequestPage param) {
        return employeeService.page(departmentId, status, name, employeeNo, param);
    }

    /**
     * 新增员工
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("新增员工")
    @PostMapping("add")
    public R<String> add(@RequestBody @Validated Employee employee) {
        return employeeService.add(employee);
    }

    /**
     * 删除员工
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("删除员工")
    @GetMapping("delete")
    public R<String> delete(@RequestParam long id) {
        return employeeService.delete(id);
    }

    /**
     * 更新员工信息
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("根据主键更新员工信息")
    @PostMapping("update")
    public R<String> update(@RequestBody @Valid Employee employee) {
        if (employee.getEmployeeId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        return employeeService.update(employee);
    }

    /**
     * 查询 根据主键 id 查询
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("查询员工详情")
    @GetMapping("detail")
    public R<Employee> findById(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return employeeService.findById(id);
    }

    /**
     * 检查员工编号是否可用
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("检查员工编号是否可用")
    @GetMapping("check-employee-no")
    public R<Boolean> checkEmployeeNo(
            @RequestParam String employeeNo,
            @RequestParam(required = false) Long excludeId) {
        return employeeService.checkEmployeeNo(employeeNo, excludeId);
    }
}
