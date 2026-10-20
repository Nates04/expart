package com.wust.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户DTO
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String name;

}
