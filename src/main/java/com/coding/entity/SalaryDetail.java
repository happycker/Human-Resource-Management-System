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
 * 薪资明细表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "salary_detail")
@ApiModel(value = "SalaryDetail对象", description = "薪资明细表")
public class SalaryDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "detail_id")
    @ApiModelProperty(value = "明细ID")
    private Long detailId;

    /**
     * 薪资记录ID（外键）
     */
    @Column(name = "salary_id")
    @ApiModelProperty(value = "薪资记录ID")
    private Long salaryId;

    /**
     * 项目类型（1-收入，2-支出）
     */
    @Column(name = "item_type")
    @ApiModelProperty(value = "项目类型（1-收入，2-支出）")
    private Integer itemType;

    /**
     * 项目名称（如：基本工资、绩效奖金、迟到扣款等）
     */
    @Column(name = "item_name")
    @ApiModelProperty(value = "项目名称")
    private String itemName;

    /**
     * 金额
     */
    @Column(name = "amount")
    @ApiModelProperty(value = "金额")
    private BigDecimal amount;

    /**
     * 创建时间
     */
    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;
}
