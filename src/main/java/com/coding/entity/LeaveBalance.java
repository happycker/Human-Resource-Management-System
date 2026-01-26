package com.coding.entity;

import java.io.Serializable;
import java.math.BigDecimal;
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
 * 假期余额表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "leave_balance")
@ApiModel(value = "LeaveBalance对象", description = "假期余额表")
public class LeaveBalance implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 余额ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "balance_id")
    @ApiModelProperty(value = "余额ID")
    private Long balanceId;

    /**
     * 员工ID（外键）
     */
    @Column(name = "employee_id")
    @ApiModelProperty(value = "员工ID")
    private Long employeeId;

    /**
     * 年假余额（天）
     */
    @Column(name = "annual_leave")
    @ApiModelProperty(value = "年假余额（天）")
    private BigDecimal annualLeave;

    /**
     * 病假余额（天）
     */
    @Column(name = "sick_leave")
    @ApiModelProperty(value = "病假余额（天）")
    private BigDecimal sickLeave;

    /**
     * 调休余额（天）
     */
    @Column(name = "compensatory_leave")
    @ApiModelProperty(value = "调休余额（天）")
    private BigDecimal compensatoryLeave;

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
}
