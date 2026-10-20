package com.wust.interceptor;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.wust.dto.UserDTO;
import com.wust.utils.UserHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.wust.utils.RedisConstants.LOGIN_USER_KEY;
import static com.wust.utils.RedisConstants.LOGIN_USER_TTL;

/**
 * 刷新token拦截器
 */

public class RefreshTokenInterceptor implements HandlerInterceptor {

    // 获取srt
    private StringRedisTemplate stringRedisTemplate;
    public RefreshTokenInterceptor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取请求头中的token
        String token = request.getHeader("authorization");
        // 判断token是否存在
        // 不存在
        if(!StrUtil.isNotBlank(token)){
            // 放行，但是不刷新token时间
            return true;
        }

        // 存在
        // 获取存的数据
        String tokenKey = LOGIN_USER_KEY + token;
        Map<Object, Object> usermap = stringRedisTemplate.opsForHash().entries(tokenKey);
        // 没登陆，放行交给登录拦截器拦截
        if(usermap.isEmpty()){
            return true;
        }

        // 登录且有token，重置token时间
        // 获取userdto对象
        UserDTO userDTO = BeanUtil.fillBeanWithMap(usermap, new UserDTO(), false);
        // 放在threadlocal中
        UserHolder.saveUser(userDTO);
        // 刷新时间
        stringRedisTemplate.expire(tokenKey,LOGIN_USER_TTL, TimeUnit.MINUTES);
        return true;
    }

}
