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
 * 审批流程配置表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "approval_flow")
@ApiModel(value = "ApprovalFlow对象", description = "审批流程配置表")
public class ApprovalFlow implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 流程ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "flow_id")
    @ApiModelProperty(value = "流程ID")
    private Long flowId;

    /**
     * 请假类型（1-年假，2-病假，3-事假，4-婚假，5-产假，6-陪产假，7-调休）
     */
    @Column(name = "leave_type")
    @ApiModelProperty(value = "请假类型")
    private Integer leaveType;

    /**
     * 天数阈值（超过此天数需要多级审批）
     */
    @Column(name = "days_threshold")
    @ApiModelProperty(value = "天数阈值")
    private BigDecimal daysThreshold;

    /**
     * 一级审批人类型（1-直接上级，2-部门经理，3-指定人员）
     */
    @Column(name = "level_1_approver_type")
    @ApiModelProperty(value = "一级审批人类型（1-直接上级，2-部门经理，3-指定人员）")
    private Integer level1ApproverType;

    /**
     * 一级审批人ID（如果是指定人员）
     */
    @Column(name = "level_1_approver_id")
    @ApiModelProperty(value = "一级审批人ID")
    private Long level1ApproverId;

    /**
     * 二级审批人类型
     */
    @Column(name = "level_2_approver_type")
    @ApiModelProperty(value = "二级审批人类型")
    private Integer level2ApproverType;

    /**
     * 二级审批人ID
     */
    @Column(name = "level_2_approver_id")
    @ApiModelProperty(value = "二级审批人ID")
    private Long level2ApproverId;

    /**
     * 三级审批人类型
     */
    @Column(name = "level_3_approver_type")
    @ApiModelProperty(value = "三级审批人类型")
    private Integer level3ApproverType;

    /**
     * 三级审批人ID
     */
    @Column(name = "level_3_approver_id")
    @ApiModelProperty(value = "三级审批人ID")
    private Long level3ApproverId;

    /**
     * 状态（1-启用，0-禁用）
     */
    @Column(name = "status")
    @ApiModelProperty(value = "状态（1-启用，0-禁用）")
    private Integer status;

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
