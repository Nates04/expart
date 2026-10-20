package com.wust.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wust.pojo.Doctor;
import org.apache.ibatis.annotations.Mapper;

/**
 * 医生类mapper
 */

@Mapper
public interface DoctorMapper extends BaseMapper <Doctor>{

}
