package com.wust.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wust.mapper.HospitalMapper;
import com.wust.pojo.Department;
import com.wust.pojo.Hospital;
import com.wust.service.HospitalService;
import com.wust.utils.CacheClient;
import com.wust.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.wust.utils.RedisConstants.*;

/**
 * 医院类service实现类
 */

@Service
public class HospitalServiceImpl extends ServiceImpl<HospitalMapper, Hospital> implements HospitalService {

    @Autowired
    private StringRedisTemplate srt;

    @Autowired
    private CacheClient cacheClient;

    @Override
    public Result getHospitals() {
        // 设置redis键
        String key=HOSPITAL_LIST_KEY;
        // 查询redis
        // 存在，直接返回
        String hospitaljson = srt.opsForValue().get(key);
        if(StrUtil.isNotBlank(hospitaljson)) {
            List<Hospital> hospitals= JSONUtil.toList(hospitaljson, Hospital.class);
            return Result.ok(hospitals);
        }
        // 不存在，查数据库并保存redis返回
        List<Hospital> hospitals = list();
        srt.opsForValue().set(key, JSONUtil.toJsonStr(hospitals),HOSPITAL_LIST_TTL, TimeUnit.HOURS);
        return Result.ok(hospitals);
    }

    @Override
    public Result getHospital(Long id) {
        return cacheClient.getONE(
                HOSPITAL_ONE_KEY,
                HOSPITAL_ONE_TTL,
                TimeUnit.HOURS,
                id,
                Hospital.class,
                LOCK_HOSPITAL_KEY,
                LOCK_HOSPITAL_TTL,
                TimeUnit.SECONDS,
                id2->getById(id2)
        );
    }
}
