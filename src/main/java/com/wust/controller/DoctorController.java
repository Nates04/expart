package com.wust.controller;

import com.wust.service.DoctorService;
import com.wust.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 前端控制器
 * 医生类
 */

@RestController
@RequestMapping("/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    /**
     * 查询医生表
     */
    @GetMapping
    public Result getDoctors() {
        return doctorService.getDoctors();
    }

    /**
     * 查询医生
     */
    @GetMapping("/{id}")
    public Result getDoctorById(@PathVariable("id") Long id) {
        return doctorService.getDoctor(id);
    }
}
