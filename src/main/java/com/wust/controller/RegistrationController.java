package com.wust.controller;

import com.wust.service.RegistrationService;
import com.wust.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 前端控制器
 * 挂号类
 */

@RestController
@RequestMapping("/registration")
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    /**
     * 抢号
     */
    @PostMapping("/{scheduleId}")
    public Result register(@PathVariable Long scheduleId) {
        return registrationService.getVoucher(scheduleId);
    }

    /**
     * 取消预定挂号
     */
    @PutMapping("/cancel/{id}")
    public Result cancel(@PathVariable Long id) {
        return registrationService.cancel(id);
    }

    /**
     * 查看单个挂号状态
     */
    @GetMapping("/{id}")
    public Result get(@PathVariable Long id) {
        return registrationService.getStatusById(id);
    }

    /**
     * 查看我的所有现存挂号
     */
    @GetMapping("/my")
    public Result getMy() {
        return registrationService.getMyRegistration();
    }
}
