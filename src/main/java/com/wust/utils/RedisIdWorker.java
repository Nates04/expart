package com.wust.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * 全局唯一id生成器
 */

@Component
public class RedisIdWorker {

    //开始时间戳
    private static final long BEGIN_TIMESTAMP = 1654732800L;
    //位运算移位
    private static final int COUNT_BITS = 32;

    @Autowired
    private StringRedisTemplate srt;

    public long nextId(String keyPrefix) {
        //生成时间戳
        LocalDateTime now = LocalDateTime.now();
        long nowtimestamp=now.toEpochSecond(ZoneOffset.UTC);
        long timestamp = nowtimestamp-BEGIN_TIMESTAMP;

        //使用redis生成序列号
        //获取当前的日期精确到天
        String yyyyMMdd = now.format(DateTimeFormatter.ofPattern("yyyy:MM:dd"));
        //自增长
        long increment = srt.opsForValue().increment("icr:" + keyPrefix + ":" + yyyyMMdd);

        //组合,位运算
        return timestamp<< COUNT_BITS | increment;
    }

}
