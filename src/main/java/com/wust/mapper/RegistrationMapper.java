package com.wust.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wust.pojo.Registration;
import org.apache.ibatis.annotations.Mapper;

/**
 * 挂号类mapper
 */

@Mapper
public interface RegistrationMapper extends BaseMapper<Registration> {
}
