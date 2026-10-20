package com.wust.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wust.pojo.DoctorSchedule;
import com.wust.pojo.Registration;
import com.wust.utils.Result;
import org.springframework.transaction.annotation.Transactional;

/**
 * 挂表类service接口
 */

public interface RegistrationService extends IService<Registration> {
    Result getVoucher(Long id) ;

    // 处理业务
    // 加事务保证操作原子性
    @Transactional(rollbackFor = Exception.class)
    Result getResult(Long userId, Long scheduleId, DoctorSchedule schedule);

    Result cancel(Long id);

    Result getStatusById(Long id);

    Result getMyRegistration();
}
