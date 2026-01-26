package com.coding.mapper;

import com.coding.entity.Employee;
import tk.mybatis.mapper.common.Mapper;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * 员工表 Mapper 接口
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Repository
public interface EmployeeMapper extends Mapper<Employee> {

}
