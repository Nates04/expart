package com.wust.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wust.dto.LoginFormDTO;
import com.wust.utils.Result;
import com.wust.pojo.User;

/**
 * 用户service接口
 */

public interface UserService extends IService<User> {
    Result login(LoginFormDTO loginFormDTO);

    Result sendCode(String phone);

}
