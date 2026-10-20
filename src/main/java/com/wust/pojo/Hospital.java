package com.wust.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 医院表
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Hospital {

    /** 医院ID */
    private Long id;

    /** 医院名称 */
    private String name;

    /** 医院等级 */
    private String level;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
