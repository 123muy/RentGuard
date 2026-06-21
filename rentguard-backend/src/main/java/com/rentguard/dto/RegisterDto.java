package com.rentguard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册请求DTO
 * 包含注册所需的用户名、密码、确认密码、昵称、手机号、邮箱等信息
 */
@Data
public class RegisterDto {

    /** 用户名，长度4-20个字符，只能包含字母和数字 */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度需在4-20个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "用户名只能包含字母和数字")
    private String username;

    /** 密码，长度6-20个字符 */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度需在6-20个字符之间")
    private String password;

    /** 确认密码，必须与密码一致 */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    /** 昵称，最长50个字符 */
    @Size(max = 50, message = "昵称最长50个字符")
    private String nickname;

    /** 手机号，格式：1开头11位数字 */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 邮箱，需符合邮箱格式 */
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "邮箱格式不正确")
    private String email;
}