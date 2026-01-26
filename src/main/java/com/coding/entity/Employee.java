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
 * 员工表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "employee")
@ApiModel(value = "Employee对象", description = "员工表")
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 员工ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    @ApiModelProperty(value = "员工ID")
    private Long employeeId;

    /**
     * 员工编号（唯一）
     */
    @Column(name = "employee_no")
    @ApiModelProperty(value = "员工编号（唯一）")
    private String employeeNo;

    /**
     * 姓名
     */
    @Column(name = "name")
    @ApiModelProperty(value = "姓名")
    private String name;

    /**
     * 性别（1-男，2-女）
     */
    @Column(name = "gender")
    @ApiModelProperty(value = "性别（1-男，2-女）")
    private Integer gender;

    /**
     * 出生日期
     */
    @Column(name = "birthday")
    @ApiModelProperty(value = "出生日期")
    private LocalDate birthday;

    /**
     * 身份证号
     */
    @Column(name = "id_card")
    @ApiModelProperty(value = "身份证号")
    private String idCard;

    /**
     * 手机号
     */
    @Column(name = "phone")
    @ApiModelProperty(value = "手机号")
    private String phone;

    /**
     * 邮箱
     */
    @Column(name = "email")
    @ApiModelProperty(value = "邮箱")
    private String email;

    /**
     * 地址
     */
    @Column(name = "address")
    @ApiModelProperty(value = "地址")
    private String address;

    /**
     * 所属部门ID（外键）
     */
    @Column(name = "department_id")
    @ApiModelProperty(value = "所属部门ID")
    private Long departmentId;

    /**
     * 职位
     */
    @Column(name = "position")
    @ApiModelProperty(value = "职位")
    private String position;

    /**
     * 入职日期
     */
    @Column(name = "hire_date")
    @ApiModelProperty(value = "入职日期")
    private LocalDate hireDate;

    /**
     * 状态（1-在职，2-离职，3-试用期）
     */
    @Column(name = "status")
    @ApiModelProperty(value = "状态（1-在职，2-离职，3-试用期）")
    private Integer status;

    /**
     * 合同类型（1-正式，2-试用，3-实习）
     */
    @Column(name = "contract_type")
    @ApiModelProperty(value = "合同类型（1-正式，2-试用，3-实习）")
    private Integer contractType;

    /**
     * 合同开始日期
     */
    @Column(name = "contract_start_date")
    @ApiModelProperty(value = "合同开始日期")
    private LocalDate contractStartDate;

    /**
     * 合同结束日期
     */
    @Column(name = "contract_end_date")
    @ApiModelProperty(value = "合同结束日期")
    private LocalDate contractEndDate;

    /**
     * 基本工资
     */
    @Column(name = "salary")
    @ApiModelProperty(value = "基本工资")
    private BigDecimal salary;

    /**
     * 头像URL
     */
    @Column(name = "avatar")
    @ApiModelProperty(value = "头像URL")
    private String avatar;

    /**
     * 紧急联系人
     */
    @Column(name = "emergency_contact")
    @ApiModelProperty(value = "紧急联系人")
    private String emergencyContact;

    /**
     * 紧急联系人电话
     */
    @Column(name = "emergency_phone")
    @ApiModelProperty(value = "紧急联系人电话")
    private String emergencyPhone;

    /**
     * 学历
     */
    @Column(name = "education")
    @ApiModelProperty(value = "学历")
    private String education;

    /**
     * 专业
     */
    @Column(name = "major")
    @ApiModelProperty(value = "专业")
    private String major;

    /**
     * 毕业院校
     */
    @Column(name = "graduation_school")
    @ApiModelProperty(value = "毕业院校")
    private String graduationSchool;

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
