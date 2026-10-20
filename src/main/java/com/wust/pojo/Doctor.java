package com.wust.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 医生表
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Doctor {

    /** 医生ID */
    private Long id;

    /** 所属科室ID */
    private Long departmentId;

    /** 医生姓名 */
    private String name;

    /** 医生职称 */
    private String title;

    /** 医生简介 */
    private String introduction;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
