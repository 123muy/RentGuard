package com.rentguard.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rentguard.dto.ChangePasswordDto;
import com.rentguard.dto.LoginDto;
import com.rentguard.dto.RegisterDto;
import com.rentguard.entity.SysUser;
import com.rentguard.vo.LoginVo;
import com.rentguard.vo.UserVo;

/**
 * 用户服务接口
 * 定义用户相关的业务逻辑契约
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 用户注册
     * 校验用户名唯一性，BCrypt加密密码，写入数据库
     *
     * @param registerDto 注册请求参数
     * @return 注册成功的用户信息
     */
    UserVo register(RegisterDto registerDto);

    /**
     * 用户登录
     * 校验用户名密码，生成JWT Token，缓存用户信息到Redis
     *
     * @param loginDto 登录请求参数
     * @return LoginVo（Token + 用户信息）
     */
    LoginVo login(LoginDto loginDto);

    /**
     * 用户退出登录
     * 清除Redis中的登录缓存
     *
     * @param userId 用户ID
     */
    void logout(Long userId);

    /**
     * 获取当前登录用户信息
     * 优先从Redis缓存读取，缓存未命中则查数据库并回写缓存
     *
     * @param userId 用户ID
     * @return 用户信息视图对象
     */
    UserVo getCurrentUser(Long userId);

    /**
     * 修改密码
     * 校验旧密码是否正确，加密新密码后更新数据库，清除Redis缓存
     *
     * @param userId            当前用户ID
     * @param changePasswordDto 修改密码请求参数
     */
    void changePassword(Long userId, ChangePasswordDto changePasswordDto);
}
