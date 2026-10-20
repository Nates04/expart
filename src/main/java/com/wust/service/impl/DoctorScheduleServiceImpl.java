package com.wust.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wust.mapper.DoctorScheduleMapper;
import com.wust.pojo.DoctorSchedule;
import com.wust.service.DoctorScheduleService;
import com.wust.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.wust.utils.RedisConstants.DOCTOR_SCHEDULE_KEY;
import static com.wust.utils.RedisConstants.DOCTOR_SCHEDULE_TTL;

/**
 * 医生排班类service实现类
 */

@Service
@Slf4j
public class DoctorScheduleServiceImpl extends ServiceImpl<DoctorScheduleMapper, DoctorSchedule> implements DoctorScheduleService {

    @Autowired
    private StringRedisTemplate srt;

    @Override
    public Result add(DoctorSchedule doctorSchedule) {
        // 修改时间
        doctorSchedule.setCreateTime(LocalDateTime.now());
        doctorSchedule.setUpdateTime(LocalDateTime.now());
        save(doctorSchedule);
        return Result.ok();
    }

    @Override
    public Result getList() {
        // 获取当前日期
        LocalDate now = LocalDate.now();
        // 设置key
        String scheduleRedis=DOCTOR_SCHEDULE_KEY+now;

        // 判断redis中是否缓存,反序列化出来
        String schedulejson = srt.opsForValue().get(scheduleRedis);
        // 存在，从redis中取返回
        if(StrUtil.isNotBlank(schedulejson)) {
            List<DoctorSchedule> schedules = JSONUtil.toList(schedulejson, DoctorSchedule.class);
            return Result.ok(schedules);
        }

        // 不存在,数据库查并存入redis返回
        // 获取当日排版
        List<DoctorSchedule> doctorSchedules = lambdaQuery()
                .eq(DoctorSchedule::getWorkDate, now)
                .list();
        // 序列化后STRING结构存入redis
        srt.opsForValue().set(scheduleRedis, JSONUtil.toJsonStr(doctorSchedules),DOCTOR_SCHEDULE_TTL,TimeUnit.HOURS);
        return Result.ok(doctorSchedules);
    }
}
