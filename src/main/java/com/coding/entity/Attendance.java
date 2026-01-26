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
 * 考勤记录表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "attendance")
@ApiModel(value = "Attendance对象", description = "考勤记录表")
public class Attendance implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 考勤记录ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "attendance_id")
    @ApiModelProperty(value = "考勤记录ID")
    private Long attendanceId;

    /**
     * 员工ID（外键）
     */
    @Column(name = "employee_id")
    @ApiModelProperty(value = "员工ID")
    private Long employeeId;

    /**
     * 考勤日期
     */
    @Column(name = "attendance_date")
    @ApiModelProperty(value = "考勤日期")
    private LocalDate attendanceDate;

    /**
     * 上班打卡时间
     */
    @Column(name = "check_in_time")
    @ApiModelProperty(value = "上班打卡时间")
    private LocalDateTime checkInTime;

    /**
     * 下班打卡时间
     */
    @Column(name = "check_out_time")
    @ApiModelProperty(value = "下班打卡时间")
    private LocalDateTime checkOutTime;

    /**
     * 工作时长（小时）
     */
    @Column(name = "work_hours")
    @ApiModelProperty(value = "工作时长（小时）")
    private BigDecimal workHours;

    /**
     * 考勤状态（1-正常，2-迟到，3-早退，4-缺勤，5-请假）
     */
    @Column(name = "status")
    @ApiModelProperty(value = "考勤状态（1-正常，2-迟到，3-早退，4-缺勤，5-请假）")
    private Integer status;

    /**
     * 迟到分钟数
     */
    @Column(name = "late_minutes")
    @ApiModelProperty(value = "迟到分钟数")
    private Integer lateMinutes;

    /**
     * 早退分钟数
     */
    @Column(name = "early_minutes")
    @ApiModelProperty(value = "早退分钟数")
    private Integer earlyMinutes;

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
