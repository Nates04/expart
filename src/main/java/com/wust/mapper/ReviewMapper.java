package com.wust.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wust.pojo.Review;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评价表mapper
 */

@Mapper
public interface ReviewMapper extends BaseMapper<Review>{
}
