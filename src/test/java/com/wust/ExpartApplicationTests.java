package com.wust;

import com.wust.pojo.User;
import com.wust.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.wust.utils.RedisConstants.LOGIN_USER_KEY;

@SpringBootTest
class ExpartApplicationTests {

    @Autowired
    private StringRedisTemplate srt;

    @Autowired
    private UserService userService;

    /**
     * 创建多个对象获取多个token进行压测
     */
    @Test
    void generateTokens() throws Exception {
        // 只取前 20 个用户
        List<User> users = userService.lambdaQuery()
                .last("LIMIT 20")
                .list();

        StringBuilder csv = new StringBuilder();
        csv.append("token\n");

        for (User user : users) {
            String token = UUID.randomUUID().toString();

            String key = LOGIN_USER_KEY + token;
            Map<String, String> map = new HashMap<>();
            map.put("id", String.valueOf(user.getId()));
            map.put("name", user.getName());
            map.put("phone", user.getPhone());
            srt.opsForHash().putAll(key, map);
            srt.expire(key, 10, TimeUnit.MINUTES);

            csv.append(token).append("\n");
        }

        Files.write(Paths.get("tokens.csv"), csv.toString().getBytes());
    }
}
