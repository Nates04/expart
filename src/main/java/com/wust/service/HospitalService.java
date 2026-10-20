package com.wust.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wust.pojo.Hospital;
import com.wust.utils.Result;

/**
 * 医院类service接口
 */

public interface HospitalService extends IService<Hospital> {
    Result getHospitals();

    Result getHospital(Long id);
}
