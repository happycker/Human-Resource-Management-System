package com.coding.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 薪资记录表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "salary")
@ApiModel(value = "Salary对象", description = "薪资记录表")
public class Salary implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 薪资记录ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "salary_id")
    @ApiModelProperty(value = "薪资记录ID")
    private Long salaryId;

    /**
     * 员工ID（外键）
     */
    @Column(name = "employee_id")
    @ApiModelProperty(value = "员工ID")
    private Long employeeId;

    /**
     * 薪资月份（格式：YYYY-MM）
     */
    @Column(name = "salary_month")
    @ApiModelProperty(value = "薪资月份（格式：YYYY-MM）")
    private String salaryMonth;

    /**
     * 基本工资
     */
    @Column(name = "base_salary")
    @ApiModelProperty(value = "基本工资")
    private BigDecimal baseSalary;

    /**
     * 绩效奖金
     */
    @Column(name = "performance_bonus")
    @ApiModelProperty(value = "绩效奖金")
    private BigDecimal performanceBonus;

    /**
     * 加班费
     */
    @Column(name = "overtime_pay")
    @ApiModelProperty(value = "加班费")
    private BigDecimal overtimePay;

    /**
     * 津贴补贴
     */
    @Column(name = "allowance")
    @ApiModelProperty(value = "津贴补贴")
    private BigDecimal allowance;

    /**
     * 扣款（迟到、早退、请假等）
     */
    @Column(name = "deduction")
    @ApiModelProperty(value = "扣款")
    private BigDecimal deduction;

    /**
     * 个人所得税
     */
    @Column(name = "tax")
    @ApiModelProperty(value = "个人所得税")
    private BigDecimal tax;

    /**
     * 社保扣款
     */
    @Column(name = "social_insurance")
    @ApiModelProperty(value = "社保扣款")
    private BigDecimal socialInsurance;

    /**
     * 公积金扣款
     */
    @Column(name = "housing_fund")
    @ApiModelProperty(value = "公积金扣款")
    private BigDecimal housingFund;

    /**
     * 应发总额
     */
    @Column(name = "total_amount")
    @ApiModelProperty(value = "应发总额")
    private BigDecimal totalAmount;

    /**
     * 实发金额
     */
    @Column(name = "actual_amount")
    @ApiModelProperty(value = "实发金额")
    private BigDecimal actualAmount;

    /**
     * 状态（1-待发放，2-已发放，3-已取消）
     */
    @Column(name = "status")
    @ApiModelProperty(value = "状态（1-待发放，2-已发放，3-已取消）")
    private Integer status;

    /**
     * 发放日期
     */
    @Column(name = "pay_date")
    @ApiModelProperty(value = "发放日期")
    private LocalDate payDate;

    /**
     * 备注
     */
    @Column(name = "remark")
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @Column(name = "deleted")
    @ApiModelProperty(value = "逻辑删除：0-未删除，1-已删除")
    private Integer deleted;
}
