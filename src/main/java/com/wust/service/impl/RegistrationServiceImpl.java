package com.wust.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wust.dto.UserDTO;
import com.wust.mapper.RegistrationMapper;
import com.wust.pojo.DoctorSchedule;
import com.wust.pojo.Registration;
import com.wust.service.DoctorScheduleService;
import com.wust.service.RegistrationService;
import com.wust.utils.CacheClient;
import com.wust.utils.RedisIdWorker;
import com.wust.utils.Result;
import com.wust.utils.UserHolder;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.wust.utils.RedisConstants.*;

/**
 * 挂号类service实现类
 */

@Service
@Slf4j
public class RegistrationServiceImpl extends ServiceImpl<RegistrationMapper, Registration> implements RegistrationService {

    @Autowired
    private StringRedisTemplate srt;

    // 注入排班表信息
    @Autowired
    private DoctorScheduleService doctorScheduleService;

    @Autowired
    private RedisIdWorker redisIdWorker;

    @Autowired
    private RedissonClient redissonClient;

    // 创建代理对象执行getResult()
    @Autowired
    @Lazy
    private RegistrationService registrationService;

    @Autowired
    private CacheClient cacheClient;

    @Override
    public Result getVoucher(Long scheduleId)  {
        // 根据scheduleid查询排班
        DoctorSchedule schedule = doctorScheduleService.getById(scheduleId);

        // 判断threadlocal是否有user
        UserDTO user= UserHolder.getUser();
        if(user==null){
            return Result.fail("还未登录，请先登录");
        }
        // 判断之后获取userid后续使用
        Long userId = user.getId();

        // 判断排班是否存在
        if(schedule==null){
            return Result.fail("该排班不存在，请重新选择");
        }

        // 判断想要的排班是否开始
        // 日
        LocalDate workDate = schedule.getWorkDate();
        LocalDate nowymd = LocalDate.now();
        if(nowymd.isAfter(workDate)){
            // 日超过
            return Result.fail("该会诊已结束，不可挂号");
        }
        // 时分秒
        LocalTime endTime = schedule.getEndTime();
        LocalTime nowhms = LocalTime.now();
        if(nowymd.isEqual(workDate)&&nowhms.isAfter(endTime)){
            // 日相同，时超过
            return Result.fail("该会诊已结束，不可挂号");
        }

        // 判断是否还有剩余
        Integer stock = schedule.getRemainingNumber();
        // 没有剩余，返回信息
        if(stock<=0){
            return Result.fail("该会诊人数已满，不可挂号");
        }

        // redisson上锁防止一人一单多线程下同时下多单问题
        RLock lock = redissonClient.getLock(LOCK_SCHEDULE_KEY+userId);

        // 尝试获取锁
        boolean tryLock = false;
        try {
            tryLock = lock.tryLock(3L , 10L, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            return Result.fail("系统故障，请稍后再试");
        }
        // 未获取锁，说明有别的线程在执行业务，返回错误
        if(!tryLock){
            return Result.fail("此账号有其他设备再挂号，请稍后操作");
        }
        // 获取锁，执行业务
        try {
            return registrationService.getResult(userId,scheduleId,schedule);
        } finally {
            // 分布式锁，判断释放的是否为该线程的锁
            if(lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }
    }

    // 处理业务
    // 加事务保证操作原子性
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result getResult(Long userId, Long scheduleId, DoctorSchedule schedule){
        // 保证一人一单判断
        Integer usercount = query()
                .eq("user_id", userId)
                .eq("schedule_id", scheduleId)
                .in("status", 0, 1)
                .count();
        if(usercount>0){
            return Result.fail("您已经取过号，不可再次取号");
        }
        // 1. 修改排班表数据，加乐观锁
        boolean flag = doctorScheduleService.update()
                .setSql("remaining_number=remaining_number-1")
                .eq("id", scheduleId)
                .gt("remaining_number", 0)
                .update();
        // 修改不成功
        if(!flag){
            return Result.fail("号源已满，挂号失败");
        }
        // 修改成功
        // 2. 创建挂号单
        long registratioId = getRegistratioId(scheduleId, userId, schedule);
        return Result.ok(registratioId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result cancel(Long id) {
        // 获取当前用户，防止删除错误
        Long userId = UserHolder.getUser().getId();

        Registration registration = getById(id);
        if (registration == null) {
            return Result.fail("挂号记录不存在");
        }
        if (!registration.getUserId().equals(userId)) {
            return Result.fail("无权取消他人的挂号");
        }

        // 先更新挂号数据库
        // 只能是取消自己以挂号的挂号
        boolean isOK1 = update()
                .eq("id", id)
                .eq("user_id", userId)
                .set("status", 2)
                .eq("status", 0)
                .update();
        if(!isOK1){
            return Result.fail("取消失败，请重试");
        }
        // 再恢复排班数据库库存
        Long scheduleId = registration.getScheduleId();
        boolean isOK2= doctorScheduleService.update()
                .eq("id", scheduleId)
                .setSql("remaining_number=remaining_number+1")
                .update();
        if(!isOK2){
            // 异常触发回滚
            throw new RuntimeException("恢复库存失败");
        }

        // 在事务提交后删除状态缓存，避免事务尚未提交时缓存重建出旧状态。
        evictCacheAfterCommit(REGISTRATION_STATUS_KEY + id);
        // 取消挂号也会改变排班余量，提交后清理当天排班列表缓存。
        evictCacheAfterCommit(DOCTOR_SCHEDULE_KEY + LocalDate.now());
        return Result.ok("取消成功");
    }

    @Override
    public Result getStatusById(Long id) {
        return cacheClient.getONE(
                REGISTRATION_STATUS_KEY,
                REGISTRATION_STATUS_TTL,
                TimeUnit.MINUTES,
                id,
                Integer.class,
                LOCK_REGISTRATION_STATUS_KEY,
                LOCK_REGISTRATION_STATUS_TTL,
                TimeUnit.SECONDS,
                id2->{
                    Registration registration = getById(id2);
                    return registration == null ? null : registration.getStatus();
                }
        );
    }

    @Override
    public Result getMyRegistration() {
        // 获取userid
        Long userId = UserHolder.getUser().getId();
        // 通过userid查询所有排号
        List<Registration> registrations = lambdaQuery()
                .eq(Registration::getUserId, userId)
                .ne(Registration::getStatus, 2)
                .orderByDesc(Registration::getCreateTime)
                .list();
        return Result.ok(registrations);
    }

    // 创建挂号单
    private long getRegistratioId(Long scheduleId, Long userId, DoctorSchedule schedule) {
        Registration registration = new Registration();
        // id
        long registratioId = redisIdWorker.nextId("registration");
        registration.setId(registratioId);
        // userid
        registration.setUserId(userId);
        // scheduleId
        registration.setScheduleId(scheduleId);
        // doctorId
        Long doctorId = schedule.getDoctorId();
        registration.setDoctorId(doctorId);
        // status
        registration.setStatus(0);
        save(registration);

        // 数据库事务提交后再删除排班缓存，避免并发读请求把旧数据重新写回缓存。
        evictCacheAfterCommit(DOCTOR_SCHEDULE_KEY + LocalDate.now());
        return registratioId;
    }

    /** 在当前事务成功提交后删除缓存；没有事务时直接删除。 */
    private void evictCacheAfterCommit(String key) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    srt.delete(key);
                }
            });
        } else {
            srt.delete(key);
        }
    }
}
