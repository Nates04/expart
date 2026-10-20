package com.wust.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 *科室表
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Department {

    /** 科室ID */
    private Long id;

    /** 所属医院ID */
    private Long hospitalId;

    /** 科室名称 */
    private String name;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}

