package com.wust.utils;

/**
 * redis键常量
 * TTL不一致，防止缓存雪崩
 */

public class RedisConstants {

//--------------------------------------用户类--------------------------------------------

    /**
     * 登录code
     */
    public static final String LOGIN_CODE_KEY = "login:code:";
    public static final Long LOGIN_CODE_TTL = 10L; //m

    /**
     * 用户登录token
     */
    public static final String LOGIN_USER_KEY = "login:token:";
    public static final Long LOGIN_USER_TTL = 30L; //m

//-------------------------------------医生类--------------------------------------------

    /**
     * 医生列表
     */
    public static final String DOCTOR_LIST_KEY = "doctors";
    public static final Long DOCTOR_LIST_TTL = 12L; //h

    /**
     * 单个医生
     */
    public static final String DOCTOR_ONE_KEY = "doctor:";
    public static final Long DOCTOR_ONE_TTL = 48L; //h

    /**
     * 互斥锁
     */
    public static final String LOCK_DOCTOR_KEY = "lock:doctor:";
    public static final Long LOCK_DOCTOR_TTL = 10L; //s

//-------------------------------------科室类--------------------------------------------

    /**
     * 科室列表
     */
    public static final String DEPARTMENT_LIST_KEY = "departments";
    public static final Long DEPARTMENT_LIST_TTL = 24L; //h

    /**
     * 单个医生
     */
    public static final String DEPARTMENT_ONE_KEY = "department:";
    public static final Long DEPARTMENT_ONE_TTL = 48L; //h

    /**
     * 互斥锁
     */
    public static final String LOCK_DEPARTMENT_KEY = "lock:department:";
    public static final Long LOCK_DEPARTMENT_TTL = 10L; //s

//-------------------------------------医院类--------------------------------------------

    /**
     * 医院类
     */
    public static final String HOSPITAL_LIST_KEY = "hospitals";
    public static final Long HOSPITAL_LIST_TTL = 24L; //h

    /**
     * 单个医生
     */
    public static final String HOSPITAL_ONE_KEY = "hospital:";
    public static final Long HOSPITAL_ONE_TTL = 48L; //h

    /**
     * 互斥锁
     */
    public static final String LOCK_HOSPITAL_KEY = "lock:hospital:";
    public static final Long LOCK_HOSPITAL_TTL = 10L; //s
//--------------------------------------医生排班类----------------------------------------

    /**
     * 排班列表
     */
    public static final String DOCTOR_SCHEDULE_KEY="schedule:date:";
    public static final Long DOCTOR_SCHEDULE_TTL = 1L; //h

//-------------------------------------挂号类--------------------------------------------

    /**
     * 挂号一人一单redisson的key
     */
    public static final String LOCK_SCHEDULE_KEY="lock:schedule:";
    // 时间redisson设置

    /**
     * 查询单个挂号
     */
    public static final String REGISTRATION_STATUS_KEY="registration:status:";
    public static final Long REGISTRATION_STATUS_TTL = 2L; //m

    /**
     * 互斥锁
     */
    public static final String LOCK_REGISTRATION_STATUS_KEY = "lock:status:";
    public static final Long LOCK_REGISTRATION_STATUS_TTL = 10L; //s
}
