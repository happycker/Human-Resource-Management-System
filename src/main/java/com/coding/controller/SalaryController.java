package com.coding.controller;

import com.coding.entity.Salary;
import com.coding.entity.SalaryDetail;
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
import com.coding.service.ISalaryService;
import io.swagger.annotations.ApiParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;

/**
 * <p>
 * 薪资记录表 前端控制器
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Slf4j
@Api(tags = "薪资管理")
@RequestMapping(Const.API + "salary")
@RequiredArgsConstructor
@RestController
public class SalaryController {

    private final ISalaryService salaryService;

    @ApiOperation("分页查询薪资记录")
    @GetMapping("page")
    public PageResult<Salary> page(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String salaryMonth,
            @RequestParam(required = false) Integer status,
            @Validated RequestPage param) {
        return salaryService.page(employeeId, salaryMonth, status, param);
    }

    /**
     * 新增薪资记录
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("新增薪资记录")
    @PostMapping("add")
    public R<String> add(@RequestBody @Validated Salary salary) {
        return salaryService.add(salary);
    }

    /**
     * 删除薪资记录
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("删除薪资记录")
    @GetMapping("delete")
    public R<String> delete(@RequestParam long id) {
        return salaryService.delete(id);
    }

    /**
     * 更新薪资记录
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("根据主键更新薪资记录")
    @PostMapping("update")
    public R<String> update(@RequestBody @Valid Salary salary) {
        if (salary.getSalaryId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        return salaryService.update(salary);
    }

    /**
     * 查询 根据主键 id 查询
     * @author roma@guanweiming.com
     * @date 2025/01/24
     **/
    @ApiOperation("查询薪资记录详情")
    @GetMapping("detail")
    public R<Salary> findById(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return salaryService.findById(id);
    }

    @ApiOperation("生成薪资记录（自动计算）")
    @PostMapping("generate")
    public R<Salary> generateSalary(
            @RequestParam Long employeeId,
            @RequestParam String salaryMonth) {
        return salaryService.generateSalary(employeeId, salaryMonth);
    }

    @ApiOperation("批量生成薪资记录")
    @PostMapping("batch-generate")
    public R<String> batchGenerateSalary(
            @RequestParam String salaryMonth,
            @RequestParam(required = false) Long departmentId) {
        return salaryService.batchGenerateSalary(salaryMonth, departmentId);
    }

    @ApiOperation("发放薪资")
    @PostMapping("pay")
    public R<String> paySalary(
            @RequestParam long id,
            @RequestParam(required = false) String payDate) {
        LocalDate pay = payDate != null ? LocalDate.parse(payDate) : LocalDate.now();
        return salaryService.paySalary(id, pay);
    }

    @ApiOperation("批量发放薪资")
    @PostMapping("batch-pay")
    public R<String> batchPaySalary(
            @RequestBody List<Long> ids,
            @RequestParam(required = false) String payDate) {
        LocalDate pay = payDate != null ? LocalDate.parse(payDate) : LocalDate.now();
        return salaryService.batchPaySalary(ids, pay);
    }

    @ApiOperation("获取薪资明细列表")
    @GetMapping("details")
    public R<List<SalaryDetail>> getDetails(@RequestParam Long salaryId) {
        return salaryService.getDetails(salaryId);
    }

    @ApiOperation("保存薪资明细")
    @PostMapping("details/save")
    public R<String> saveDetails(
            @RequestParam Long salaryId,
            @RequestBody List<SalaryDetail> details) {
        return salaryService.saveDetails(salaryId, details);
    }

    @ApiOperation("获取薪资统计")
    @GetMapping("statistics")
    public R<Map<String, Object>> getStatistics(
            @RequestParam(required = false) String salaryMonth,
            @RequestParam(required = false) Long departmentId) {
        return salaryService.getStatistics(salaryMonth, departmentId);
    }
}
