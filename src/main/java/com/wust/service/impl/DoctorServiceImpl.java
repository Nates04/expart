package com.wust.service.impl;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wust.mapper.DoctorMapper;
import com.wust.pojo.Doctor;
import com.wust.service.DoctorService;
import com.wust.utils.CacheClient;
import com.wust.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.wust.utils.RedisConstants.*;
import static jodd.util.ThreadUtil.sleep;

/**
 * 医生类service
 */

@Service
public class DoctorServiceImpl extends ServiceImpl<DoctorMapper, Doctor> implements DoctorService {

    @Autowired
    private StringRedisTemplate srt;

    @Autowired
    private CacheClient cacheClient;

    @Override
    public Result getDoctors() {
        // 设置redis键
        String key=DOCTOR_LIST_KEY;
        // 查询redis
        // 存在，直接返回
        String doctorjson = srt.opsForValue().get(key);
        if(StrUtil.isNotBlank(doctorjson)) {
            List<Doctor> doctors = JSONUtil.toList(doctorjson, Doctor.class);
            return Result.ok(doctors);
        }
        // 不存在，查数据库并保存redis返回
        List<Doctor> doctors = list();
        srt.opsForValue().set(key, JSONUtil.toJsonStr(doctors),DOCTOR_LIST_TTL, TimeUnit.HOURS);
        return Result.ok(doctors);
    }

    // 整体类似于dcl
    @Override
    public Result getDoctor(Long id) {

        // 使用抽象方法
        return cacheClient.getONE(
                DOCTOR_ONE_KEY,
                DOCTOR_ONE_TTL,
                TimeUnit.HOURS,
                id,
                Doctor.class,
                LOCK_DOCTOR_KEY,
                LOCK_DOCTOR_TTL,
                TimeUnit.SECONDS,
                id2->getById(id2)
        );

        /* 不使用抽象方法
        // 存在
        // 设置医生redis键名
        String key=DOCTOR_ONE_KEY+id;
        // 设置互斥锁redis键名
        String lockKey=LOCK_DOCTOR_KEY+id;
        // 查询redis
        String doctorjson = srt.opsForValue().get(key);
        if(doctorjson != null) {
            // 且有值
            if(doctorjson.isEmpty()) {
                return Result.ok("您查询的医生不存在");
            }
            Doctor doctor = JSONUtil.toBean(doctorjson, Doctor.class);
            return Result.ok(doctor);
        }

        // 不存在
        // 尝试获取互斥锁，解决缓存击穿问题
        String lockkey=LOCK_DOCTOR_KEY+id;
        // 节省空间
        Doctor doctor;
        // 获取到锁，保存到redis
        boolean tryLock = tryLock(lockkey);
        // 没获取到锁，递归反复请求
        if (!tryLock) {
            sleep(200);
            return getDoctor(id);
        }
        // 获取到锁
        try {
            // 再次判断redis中是否存在
            String doctorjsoncheck = srt.opsForValue().get(key);
            // 存在
            if(doctorjsoncheck != null) {
                // 且有值
                if(doctorjsoncheck.isEmpty()) {
                    return Result.ok("您查询的医生不存在");
                }
                Doctor doctorcheck = JSONUtil.toBean(doctorjsoncheck, Doctor.class);
                return Result.ok(doctorcheck);
            }
            // 不存在
            // 查数据库
            doctor = getById(id);
            // 数据库中存在，保存到redis返回
            if (doctor != null) {
                srt.opsForValue().set(key, JSONUtil.toJsonStr(doctor), DOCTOR_ONE_TTL, TimeUnit.HOURS);
                return Result.ok(doctor);
            }
            // 数据库中不存在，返回值错误并吧null存到redis,防止缓存穿透
            srt.opsForValue().set(key, "", 1, TimeUnit.MINUTES);
            return Result.ok("您查询的医生不存在");
        }finally {
            unlock(lockkey);
        }
        */
    }

    // 尝试获取锁
    public boolean tryLock(String lockkey) {
        Boolean flag = srt.opsForValue().setIfAbsent(lockkey, "1", LOCK_DOCTOR_TTL, TimeUnit.SECONDS);
        return BooleanUtil.isTrue(flag);
    }

    // 释放锁
    public void unlock(String lockkey) {
        srt.delete(lockkey);
    }

}
