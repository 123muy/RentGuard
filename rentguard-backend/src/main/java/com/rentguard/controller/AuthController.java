package com.rentguard.controller;

import com.rentguard.common.exception.BusinessException;
import com.rentguard.common.result.Result;
import com.rentguard.dto.ChangePasswordDto;
import com.rentguard.dto.LoginDto;
import com.rentguard.dto.RegisterDto;
import com.rentguard.service.SysUserService;
import com.rentguard.vo.LoginVo;
import com.rentguard.vo.UserVo;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 用户认证控制器
 * 处理注册、登录、退出、获取当前用户、修改密码等认证相关请求
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final SysUserService sysUserService;

    public AuthController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    /**
     * 用户注册
     * POST /auth/register
     */
    @PostMapping("/register")
    public Result<UserVo> register(@Valid @RequestBody RegisterDto registerDto) {
        UserVo userVo = sysUserService.register(registerDto);
        return Result.success("注册成功", userVo);
    }

    /**
     * 用户登录
     * POST /auth/login
     */
    @PostMapping("/login")
    public Result<LoginVo> login(@Valid @RequestBody LoginDto loginDto) {
        log.info("[DIAG] Controller received loginDto: username={}, password length={}, password first3={}",
                loginDto.getUsername(),
                loginDto.getPassword() != null ? loginDto.getPassword().length() : 0,
                loginDto.getPassword() != null && loginDto.getPassword().length() >= 3
                        ? loginDto.getPassword().substring(0, 3) : "N/A");
        LoginVo loginVo = sysUserService.login(loginDto);
        return Result.success("登录成功", loginVo);
    }

    /**
     * 用户退出
     * POST /auth/logout
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        Long userId = getCurrentUserId();
        sysUserService.logout(userId);
        return Result.success("退出成功");
    }

    /**
     * 获取当前登录用户信息
     * GET /auth/me
     */
    @GetMapping("/me")
    public Result<UserVo> getCurrentUser() {
        Long userId = getCurrentUserId();
        UserVo userVo = sysUserService.getCurrentUser(userId);
        return Result.success(userVo);
    }

    /**
     * 修改密码
     * PUT /auth/password
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDto changePasswordDto) {
        Long userId = getCurrentUserId();
        sysUserService.changePassword(userId, changePasswordDto);
        return Result.success("密码修改成功，请重新登录");
    }

    /**
     * 从 SecurityContext 获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BusinessException(401, "未登录或Token已过期");
        }
        return (Long) authentication.getPrincipal();
    }
}