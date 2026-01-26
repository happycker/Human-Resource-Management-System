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
 * 部门表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "department")
@ApiModel(value = "Department对象", description = "部门表")
public class Department implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 部门ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "department_id")
    @ApiModelProperty(value = "部门ID")
    private Long departmentId;

    /**
     * 部门名称
     */
    @Column(name = "department_name")
    @ApiModelProperty(value = "部门名称")
    private String departmentName;

    /**
     * 部门编码（唯一）
     */
    @Column(name = "department_code")
    @ApiModelProperty(value = "部门编码（唯一）")
    private String departmentCode;

    /**
     * 父部门ID（0表示顶级部门）
     */
    @Column(name = "parent_id")
    @ApiModelProperty(value = "父部门ID（0表示顶级部门）")
    private Long parentId;

    /**
     * 部门经理ID（外键关联员工表）
     */
    @Column(name = "manager_id")
    @ApiModelProperty(value = "部门经理ID")
    private Long managerId;

    /**
     * 部门描述
     */
    @Column(name = "description")
    @ApiModelProperty(value = "部门描述")
    private String description;

    /**
     * 排序号
     */
    @Column(name = "sort_order")
    @ApiModelProperty(value = "排序号")
    private Integer sortOrder;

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

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @Column(name = "deleted")
    @ApiModelProperty(value = "逻辑删除：0-未删除，1-已删除")
    private Integer deleted;
}
