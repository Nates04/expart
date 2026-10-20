package com.wust.utils;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 单条数据缓存工具：缓存空值处理缓存穿透，互斥锁降低缓存击穿时的数据库压力。
 */

@Component
public class CacheClient {

    // 自旋次数
    private static final int MAX_RETRIES = 15;
    // 自旋间间隔时间
    private static final long RETRY_INTERVAL_MILLIS = 100L;

    // lua脚本实现 比较操作线程 和 删除缓存
    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                    "return redis.call('del', KEYS[1]) else return 0 end",
            Long.class
    );

    @Autowired
    private StringRedisTemplate srt;

    /**
     * 获取单条缓存数据。
     * @param redisCachekey 缓存 key 前缀
     * @param redisCacheTTL 缓存过期时间
     * @param redisCacheTTLTimeUnit 缓存过期时间单位
     * @param id 数据 ID
     * @param type 返回数据类型
     * @param lockKey 互斥锁 key 前缀
     * @param lockTTL 互斥锁过期时间
     * @param lockTTLTimeUnit 互斥锁过期时间单位
     * @param dbFactory 缓存未命中时的数据库查询方法
     */
    public <ID, R> Result getONE(
            String redisCachekey,
            Long redisCacheTTL,
            TimeUnit redisCacheTTLTimeUnit,
            ID id,
            Class<R> type,
            String lockKey,
            Long lockTTL,
            TimeUnit lockTTLTimeUnit,
            Function<ID, R> dbFactory) {

        String key = redisCachekey + id;
        String lockkey = lockKey + id;

        for (int i = 0; i < MAX_RETRIES; i++) {
            String json = srt.opsForValue().get(key);

            if (json != null) {
                return parseCacheValue(json, type);
            }

            // redis存储互斥锁key
            // 使用唯一标识作为锁值，确保只有锁持有者可以释放锁。
            String lockValue = UUID.randomUUID().toString();
            Boolean acquired = srt.opsForValue().setIfAbsent(
                    lockkey, lockValue, lockTTL, lockTTLTimeUnit);

            // 修改失败，休眠自旋
            if (!BooleanUtil.isTrue(acquired)) {
                sleepBeforeRetry();
                continue;
            }

            // 修改成功
            try {
                // Double-Check：等待期间其他线程可能已经重建缓存。
                json = srt.opsForValue().get(key);
                // redis有缓存
                if (json != null) {
                    return parseCacheValue(json, type);
                }

                // redis中无缓存，函数式接口获取数据
                R value = dbFactory.apply(id);
                // 数据库中不存在
                if (value == null) {
                    // 空字符串作为空值缓存，短 TTL 防止缓存穿透。
                    srt.opsForValue().set(key, "", 1, TimeUnit.MINUTES);
                    return Result.ok("您查询的目标不存在");
                }

                // 数据中存在保存到redis中
                srt.opsForValue().set(
                        key, JSONUtil.toJsonStr(value), redisCacheTTL, redisCacheTTLTimeUnit);
                return Result.ok(value);
            } finally {
                // Lua 保证比较锁值和删除操作原子执行，避免误删其他线程的锁。
                srt.execute(UNLOCK_SCRIPT, Collections.singletonList(lockkey), lockValue);
            }
        }

        // 不无限递归/自旋；锁长时间未释放时明确返回可重试错误。
        return Result.fail("查询繁忙，请稍后重试");
    }

    // 返回redis缓存的对象
    private <R> Result parseCacheValue(String json, Class<R> type) {
        // 判空
        if (json.isEmpty()) {
            return Result.ok("您查询的目标不存在");
        }
        return Result.ok(JSONUtil.toBean(json, type));
    }

    // 自旋休眠时间
    private void sleepBeforeRetry() {
        try {
            Thread.sleep(RETRY_INTERVAL_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("等待缓存重建时线程被中断", e);
        }
    }
}
