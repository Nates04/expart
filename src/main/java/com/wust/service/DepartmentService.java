package com.wust.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wust.pojo.Department;
import com.wust.utils.Result;

/**
 * 科室类service接口
 */

public interface DepartmentService extends IService<Department> {
    Result getDepartments();

    Result getDepartment(Long id);
}
