package com.wust.controller;

import cn.hutool.core.bean.BeanUtil;
import com.wust.dto.LoginFormDTO;
import com.wust.dto.UserDTO;
import com.wust.pojo.User;
import com.wust.utils.Result;
import com.wust.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 前端控制器
 * 用户类
 */

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 发送验证码
     */
    @PostMapping("/code")
    public Result sendCode(@RequestParam("phone") String phone) {
        return userService.sendCode(phone);
    }

    /**
     * 手机号登录注册
     */
    @PostMapping("/login")
    public Result login(@RequestBody LoginFormDTO loginFormDTO) {
        return userService.login(loginFormDTO);
    }

    /**
     * 查看个人信息
     */
    @GetMapping("/me")
    public Result me() {
        // TODO 这里的登录拦截器还没实现且查询的总是id=1的对象后续完成
        // UserDTO user = UserHolder.getUser();

        // TODO 模拟实现
        User user = userService.getById(1);
        UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
        return Result.ok(userDTO);
    }

}
