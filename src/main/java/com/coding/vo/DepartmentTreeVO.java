package com.coding.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 部门树形结构VO
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Data
@ApiModel(value = "DepartmentTreeVO对象", description = "部门树形结构")
public class DepartmentTreeVO {

    @ApiModelProperty(value = "部门ID")
    private Long departmentId;

    @ApiModelProperty(value = "部门名称")
    private String departmentName;

    @ApiModelProperty(value = "部门编码")
    private String departmentCode;

    @ApiModelProperty(value = "父部门ID")
    private Long parentId;

    @ApiModelProperty(value = "部门经理ID")
    private Long managerId;

    @ApiModelProperty(value = "部门描述")
    private String description;

    @ApiModelProperty(value = "排序号")
    private Integer sortOrder;

    @ApiModelProperty(value = "状态（1-启用，0-禁用）")
    private Integer status;

    @ApiModelProperty(value = "员工数量")
    private Integer employeeCount;

    @ApiModelProperty(value = "子部门列表")
    private List<DepartmentTreeVO> children;
}
