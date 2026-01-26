package com.coding.mapper;

import com.coding.entity.LeaveApplication;
import tk.mybatis.mapper.common.Mapper;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * 请假申请表 Mapper 接口
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Repository
public interface LeaveApplicationMapper extends Mapper<LeaveApplication> {

}
