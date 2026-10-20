package com.wust.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wust.pojo.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户mapper
 */

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
