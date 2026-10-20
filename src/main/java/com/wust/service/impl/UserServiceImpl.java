package com.wust.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wust.dto.LoginFormDTO;
import com.wust.dto.UserDTO;
import com.wust.utils.RegexUtils;
import com.wust.utils.Result;
import com.wust.mapper.UserMapper;
import com.wust.pojo.User;
import com.wust.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.wust.utils.RedisConstants.*;
import static com.wust.utils.SystemConstants.USER_NICK_NAME_PREFIX;

/**
 * 用户service
 */

@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private StringRedisTemplate srt;

    @Override
    public Result login(LoginFormDTO loginFormDTO) {
        // 获取信息
        String phone = loginFormDTO.getPhone();
        String code= loginFormDTO.getCode();
        // 校验手机号规范
        boolean phoneInvalid = RegexUtils.isPhoneInvalid(phone);
        // 不规范，直接返回错误
        if (phoneInvalid) {
            return Result.fail("输入的手机号格式错误，请重新输入");
        }
        // 规范，对比code+phone
        String redisCode = srt.opsForValue().get(LOGIN_CODE_KEY + phone);
        // 不存在，返回错误
        if(redisCode == null || redisCode.isEmpty()) {
            return Result.fail("输入的验证码不存在，请重新输入");
        }
        // 不正确，返回错误
        if(!redisCode.equals(code)) {
            return Result.fail("输入的验证码错误，请重新输入");
        }

        // 正确
        // 判断用户是否存在
        User user = query().eq("phone", phone).one();
        // 不存在，创建对象
        if(user == null) {
            user=createUserWithPhone(phone);
        }

        // 存在，储存用户登陆凭证到redis
        // uuid设计token
        String token = UUID.randomUUID().toString();
        // user转换为userdto防止暴露信息
        UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
        // userdto存储到reids
        // 1.先转换为map
        Map<String, Object> userDTOMap = BeanUtil.beanToMap(userDTO,
                new HashMap<>(),
                CopyOptions.create()
                        .setIgnoreNullValue(true)
                        .setFieldValueEditor((a, b) -> b.toString())
        );
        // 2.hash存储
        String tokenKey = LOGIN_USER_KEY + token;
        srt.opsForHash().putAll(tokenKey,userDTOMap);
        // 3.设置过期时间
        srt.expire(tokenKey,LOGIN_USER_TTL,TimeUnit.MINUTES);
        return Result.ok(token);
    }
    //根据手机创建对象
    private User createUserWithPhone(String phone) {
        User user = new User();
        user.setPhone(phone);
        user.setName(USER_NICK_NAME_PREFIX+
                RandomUtil.randomString(10));
        // 默认密码
        String password = "666666";
        user.setPassword(password);
        // 模拟发送到打印台
        log.info("创建用户成功，默认密码为：{}",password);
        save(user);
        return user;
    }

    @Override
    public Result sendCode(String phone) {
        // 校验手机号规范
        boolean phoneInvalid = RegexUtils.isPhoneInvalid(phone);
        // 不规范，直接返回错误
        if (phoneInvalid) {
            return Result.fail("输入的手机号格式错误，请重新输入");
        }
        // 规范，生成验证码
        String code = RandomUtil.randomNumbers(6);
        // string存储验证码到redis
        srt.opsForValue().set(LOGIN_CODE_KEY+phone, code,LOGIN_CODE_TTL, TimeUnit.MINUTES);
        // 模拟发送到打印台
        log.info("本次验证码为：{}",code);
        return Result.ok(code);
    }

}
