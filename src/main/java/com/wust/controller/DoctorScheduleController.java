package com.wust.controller;

import com.wust.pojo.DoctorSchedule;
import com.wust.service.DoctorScheduleService;
import com.wust.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前端控制器
 * 医生排版类
 */

@RestController
@RequestMapping("/dss")
public class DoctorScheduleController {

    @Autowired
    private DoctorScheduleService doctorScheduleService;

    /**
     * 获取排班表
     */
    @GetMapping
    public Result getDoctorSchedules() {
        return doctorScheduleService.getList();
    }

    /**
     * 获取单个排班
     */
    @GetMapping("/{id}")
    public Result getDoctorSchedule(@PathVariable int id) {
        DoctorSchedule doctorSchedule = doctorScheduleService.getById(id);
        return Result.ok(doctorSchedule);
    }

    /**
     * 增加排班
     */
    @PostMapping
    public Result addDoctorSchedule(@RequestBody DoctorSchedule doctorSchedule) {
        return doctorScheduleService.add(doctorSchedule);
    }
}
