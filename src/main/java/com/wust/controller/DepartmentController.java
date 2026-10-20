package com.wust.controller;

import com.wust.pojo.Department;
import com.wust.service.DepartmentService;
import com.wust.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 前端控制器
 * 科室类
 */

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    /**
     * 查询科室表
     */
    @GetMapping
    public Result getDepartments() {
        return departmentService.getDepartments();
    }

    /**
     * 查询单个科室
     */
    @GetMapping("/{id}")
    public Result getDepartmentById(@PathVariable("id") Long id) {
        return departmentService.getDepartment(id);
    }
}
