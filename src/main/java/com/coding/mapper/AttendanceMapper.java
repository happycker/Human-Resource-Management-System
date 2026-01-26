package com.coding.mapper;

import com.coding.entity.Attendance;
import tk.mybatis.mapper.common.Mapper;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * 考勤记录表 Mapper 接口
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-24
 */
@Repository
public interface AttendanceMapper extends Mapper<Attendance> {

}
