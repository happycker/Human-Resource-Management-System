package com.coding.mapper;

import com.coding.entity.Salary;
import tk.mybatis.mapper.common.Mapper;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * 薪资记录表 Mapper 接口
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Repository
public interface SalaryMapper extends Mapper<Salary> {

}
