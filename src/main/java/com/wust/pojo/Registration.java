package com.wust.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 挂号表
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Registration {

    /** 挂号ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 医生ID */
    private Long doctorId;

    /** 排班ID */
    private Long scheduleId;

    /** 挂号时间 */
    private LocalDateTime createTime;

    /**
     * 挂号状态
     * 0：已预约
     * 1：已完成
     * 2：已取消
     */
    private Integer status;

    /** 更新时间 */
    private LocalDateTime updateTime;
}