package com.wust.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wust.mapper.DepartmentMapper;
import com.wust.pojo.Department;
import com.wust.service.DepartmentService;
import com.wust.utils.CacheClient;
import com.wust.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.wust.utils.RedisConstants.*;

/**
 * 科室类service实现类
 */

@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements DepartmentService {

    @Autowired
    private StringRedisTemplate srt;

    @Autowired
    private CacheClient cacheClient;

    @Override
    public Result getDepartments() {
        // 设置redis键
        String key=DEPARTMENT_LIST_KEY;
        // 查询redis
        // 存在，直接返回
        String departmentjson = srt.opsForValue().get(key);
        if(StrUtil.isNotBlank(departmentjson)) {
            List<Department> departments= JSONUtil.toList(departmentjson, Department.class);
            return Result.ok(departments);
        }
        // 不存在，查数据库并保存redis返回
        List<Department> departments = list();
        srt.opsForValue().set(key, JSONUtil.toJsonStr(departments),DEPARTMENT_LIST_TTL, TimeUnit.HOURS);
        return Result.ok(departments);
    }

    @Override
    public Result getDepartment(Long id) {

        return cacheClient.getONE(
                DEPARTMENT_ONE_KEY,
                DEPARTMENT_ONE_TTL,
                TimeUnit.HOURS,
                id,
                Department.class,
                LOCK_DEPARTMENT_KEY,
                LOCK_DEPARTMENT_TTL,
                TimeUnit.SECONDS,
                id2->getById(id2)
        );
    }
}
