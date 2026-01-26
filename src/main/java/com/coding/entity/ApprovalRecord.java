package com.coding.entity;

import java.io.Serializable;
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
 * 审批记录表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "approval_record")
@ApiModel(value = "ApprovalRecord对象", description = "审批记录表")
public class ApprovalRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    @ApiModelProperty(value = "记录ID")
    private Long recordId;

    /**
     * 申请ID（外键）
     */
    @Column(name = "application_id")
    @ApiModelProperty(value = "申请ID")
    private Long applicationId;

    /**
     * 审批人ID（外键）
     */
    @Column(name = "approver_id")
    @ApiModelProperty(value = "审批人ID")
    private Long approverId;

    /**
     * 审批层级（1-一级，2-二级，3-三级）
     */
    @Column(name = "approval_level")
    @ApiModelProperty(value = "审批层级（1-一级，2-二级，3-三级）")
    private Integer approvalLevel;

    /**
     * 审批结果（1-通过，2-拒绝）
     */
    @Column(name = "approval_status")
    @ApiModelProperty(value = "审批结果（1-通过，2-拒绝）")
    private Integer approvalStatus;

    /**
     * 审批意见
     */
    @Column(name = "approval_comment")
    @ApiModelProperty(value = "审批意见")
    private String approvalComment;

    /**
     * 审批时间
     */
    @Column(name = "approval_time")
    @ApiModelProperty(value = "审批时间")
    private LocalDateTime approvalTime;

    /**
     * 创建时间
     */
    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;
}
