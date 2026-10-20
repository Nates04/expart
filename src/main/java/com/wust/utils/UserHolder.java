package com.wust.utils;

import com.wust.dto.UserDTO;

/**
 * 获取当前用户  +  threadlocal
 */

public class UserHolder {
    /*
    ThreadLocal 是"往当前线程的抽屉里存东西"，而不是"创建一个新抽屉"——抽屉（线程）早就存在了，你只是拿了一把钥匙（ThreadLocal 对象）去操作它,
    这就是线程的所有类都能获得UserHoldr的原因，因为已经把他公示了
    ThreadLocal 只是钥匙，不创建线程
    static final 让钥匙全局共享但数据线程隔离
    任何地方都能用 UserHolder.getUser() 获取当前用户
    必须在请求结束后 remove()，尤其在线程池场景
     */
    private static final ThreadLocal<UserDTO> tl = new ThreadLocal<>();

    /**
     * 保存当前登录用户
     */
    public static void saveUser(UserDTO user){
        tl.set(user);
    }

    /**
     * 获取当前登录用户
     */
    public static UserDTO getUser(){
        return tl.get();
    }

    /**
     * 移除当前登录用户
     */
    public static void removeUser(){
        tl.remove();
    }
}
