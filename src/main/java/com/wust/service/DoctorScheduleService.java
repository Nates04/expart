package com.wust.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wust.pojo.DoctorSchedule;
import com.wust.utils.Result;

/**
 * 医生排版类service接口
 */

public interface DoctorScheduleService extends IService<DoctorSchedule> {
    Result add(DoctorSchedule doctorSchedule);

    Result getList();

}
