package com.wust.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wust.pojo.Hospital;
import org.apache.ibatis.annotations.Mapper;

/**
 * 医院类mapper
 */

@Mapper
public interface HospitalMapper extends BaseMapper <Hospital> {
}
