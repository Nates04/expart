package com.wust.controller;

import com.wust.pojo.Hospital;
import com.wust.service.HospitalService;
import com.wust.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 前端控制器
 * 医院类
 */

@RestController
@RequestMapping("/hospitals")
public class HospitalController {

    @Autowired
    private HospitalService hospitalService;

    /**
     * 查询医院表
     */
    @GetMapping
    public Result getHospitals() {
        return hospitalService.getHospitals();
    }

    /**
     * 查询单个医院
     */
    @GetMapping("/{id}")
    public Result getHospitalById(@PathVariable Long id) {
        return hospitalService.getHospital(id);
    }
}
