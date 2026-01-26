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
 * 请假申请表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "leave_application")
@ApiModel(value = "LeaveApplication对象", description = "请假申请表")
public class LeaveApplication implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 申请ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_id")
    @ApiModelProperty(value = "申请ID")
    private Long applicationId;

    /**
     * 申请人ID（外键）
     */
    @Column(name = "employee_id")
    @ApiModelProperty(value = "申请人ID")
    private Long employeeId;

    /**
     * 请假类型（1-年假，2-病假，3-事假，4-婚假，5-产假，6-陪产假，7-调休）
     */
    @Column(name = "leave_type")
    @ApiModelProperty(value = "请假类型（1-年假，2-病假，3-事假，4-婚假，5-产假，6-陪产假，7-调休）")
    private Integer leaveType;

    /**
     * 开始日期
     */
    @Column(name = "start_date")
    @ApiModelProperty(value = "开始日期")
    private LocalDate startDate;

    /**
     * 结束日期
     */
    @Column(name = "end_date")
    @ApiModelProperty(value = "结束日期")
    private LocalDate endDate;

    /**
     * 请假天数
     */
    @Column(name = "days")
    @ApiModelProperty(value = "请假天数")
    private BigDecimal days;

    /**
     * 请假原因
     */
    @Column(name = "reason")
    @ApiModelProperty(value = "请假原因")
    private String reason;

    /**
     * 审批状态（1-待审批，2-审批中，3-已通过，4-已拒绝，5-已取消）
     */
    @Column(name = "status")
    @ApiModelProperty(value = "审批状态（1-待审批，2-审批中，3-已通过，4-已拒绝，5-已取消）")
    private Integer status;

    /**
     * 当前审批人ID
     */
    @Column(name = "current_approver_id")
    @ApiModelProperty(value = "当前审批人ID")
    private Long currentApproverId;

    /**
     * 附件URL
     */
    @Column(name = "attachment_url")
    @ApiModelProperty(value = "附件URL")
    private String attachmentUrl;

    /**
     * 申请时间
     */
    @Column(name = "create_time")
    @ApiModelProperty(value = "申请时间")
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
