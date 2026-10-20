package com.wust.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 医生评价表
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Review {

    /** 评价ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 医生ID */
    private Long doctorId;

    /** 挂号ID */
    private Long registrationId;

    /** 评价内容 */
    private String content;

    /** 评分：1-5分 */
    private Integer rating;

    /** 评价时间 */
    private LocalDateTime createTime;
}
