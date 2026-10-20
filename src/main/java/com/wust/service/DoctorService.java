package com.wust.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wust.pojo.Doctor;
import com.wust.utils.Result;

/**
 * 医生类service接口
 */

public interface DoctorService extends IService<Doctor> {
    Result getDoctors();

    Result getDoctor(Long id);
}
