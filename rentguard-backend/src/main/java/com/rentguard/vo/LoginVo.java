package com.rentguard.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 登录返回VO
 */
@Data
@Builder
public class LoginVo {
    /** JWT Token */
    private String token;
    /** 用户信息 */
    private UserVo user;
}