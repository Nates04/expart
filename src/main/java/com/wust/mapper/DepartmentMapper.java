package com.wust.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wust.pojo.Department;
import org.apache.ibatis.annotations.Mapper;

/**
 * 科室类mapper
 */

@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {
}
