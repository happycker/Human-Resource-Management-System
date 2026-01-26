package com.coding.entity;

import java.io.Serializable;
import java.time.LocalTime;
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
 * 考勤规则表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "attendance_rule")
@ApiModel(value = "AttendanceRule对象", description = "考勤规则表")
public class AttendanceRule implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rule_id")
    @ApiModelProperty(value = "规则ID")
    private Long ruleId;

    /**
     * 规则名称
     */
    @Column(name = "rule_name")
    @ApiModelProperty(value = "规则名称")
    private String ruleName;

    /**
     * 上班时间（如：09:00）
     */
    @Column(name = "work_start_time")
    @ApiModelProperty(value = "上班时间")
    private LocalTime workStartTime;

    /**
     * 下班时间（如：18:00）
     */
    @Column(name = "work_end_time")
    @ApiModelProperty(value = "下班时间")
    private LocalTime workEndTime;

    /**
     * 迟到阈值（分钟，如：15）
     */
    @Column(name = "late_threshold")
    @ApiModelProperty(value = "迟到阈值（分钟）")
    private Integer lateThreshold;

    /**
     * 早退阈值（分钟，如：15）
     */
    @Column(name = "early_threshold")
    @ApiModelProperty(value = "早退阈值（分钟）")
    private Integer earlyThreshold;

    /**
     * 是否弹性工作（1-是，0-否）
     */
    @Column(name = "is_flexible")
    @ApiModelProperty(value = "是否弹性工作（1-是，0-否）")
    private Integer isFlexible;

    /**
     * 弹性工作时长（小时）
     */
    @Column(name = "flexible_hours")
    @ApiModelProperty(value = "弹性工作时长（小时）")
    private Integer flexibleHours;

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
