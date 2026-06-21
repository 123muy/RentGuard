package com.rentguard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改密码请求DTO
 * 需要提供旧密码和新密码，新密码长度6-20个字符
 */
@Data
public class ChangePasswordDto {

    /** 旧密码，用于验证身份 */
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;

    /** 新密码，长度6-20个字符 */
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 20, message = "新密码长度需在6-20个字符之间")
    private String newPassword;

    /** 确认新密码，必须与新密码一致 */
    @NotBlank(message = "确认新密码不能为空")
    private String confirmNewPassword;
}
