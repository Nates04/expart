package com.wust.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wust.pojo.DoctorSchedule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 医生排班类mapper
 */

@Mapper
public interface DoctorScheduleMapper extends BaseMapper<DoctorSchedule> {
}
