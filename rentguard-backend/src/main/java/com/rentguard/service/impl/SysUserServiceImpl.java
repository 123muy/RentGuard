package com.rentguard.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rentguard.common.cache.CacheConstants;
import com.rentguard.common.cache.CacheService;
import com.rentguard.common.exception.BusinessException;
import com.rentguard.common.utils.JwtUtil;
import com.rentguard.dto.ChangePasswordDto;
import com.rentguard.dto.LoginDto;
import com.rentguard.dto.RegisterDto;
import com.rentguard.entity.SysUser;
import com.rentguard.mapper.SysUserMapper;
import com.rentguard.service.SysUserService;
import com.rentguard.vo.LoginVo;
import com.rentguard.vo.UserVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 * 使用CacheService进行三层缓存防护（穿透/雪崩/空值）
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private static final Logger log = LoggerFactory.getLogger(SysUserServiceImpl.class);

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final CacheService cacheService;

    public SysUserServiceImpl(SysUserMapper sysUserMapper,
                              PasswordEncoder passwordEncoder,
                              JwtUtil jwtUtil,
                              CacheService cacheService) {
        this.sysUserMapper = sysUserMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.cacheService = cacheService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVo register(RegisterDto registerDto) {
        SysUser existUser = sysUserMapper.selectByUsername(registerDto.getUsername());
        if (existUser != null) {
            throw new BusinessException(400, "用户名已存在");
        }
        if (registerDto.getPhone() != null && !registerDto.getPhone().isEmpty()) {
            SysUser existPhoneUser = sysUserMapper.selectByPhone(registerDto.getPhone());
            if (existPhoneUser != null) {
                throw new BusinessException(400, "手机号已被注册");
            }
        }
        if (!registerDto.getPassword().equals(registerDto.getConfirmPassword())) {
            throw new BusinessException(400, "两次输入的密码不一致");
        }

        SysUser sysUser = new SysUser();
        sysUser.setUsername(registerDto.getUsername());
        sysUser.setPassword(passwordEncoder.encode(registerDto.getPassword()));
        sysUser.setNickname(registerDto.getNickname() != null ? registerDto.getNickname() : registerDto.getUsername());
        sysUser.setPhone(registerDto.getPhone());
        sysUser.setEmail(registerDto.getEmail());
        sysUser.setStatus(1);
        sysUser.setCreateTime(LocalDateTime.now());
        sysUser.setUpdateTime(LocalDateTime.now());
        sysUserMapper.insert(sysUser);

        log.info("用户注册成功：username={}, userId={}", sysUser.getUsername(), sysUser.getId());
        return UserVo.fromEntity(sysUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVo login(LoginDto loginDto) {
        // ========== 调试诊断日志 ==========
        log.info("[DIAG] login() invoked: username={}", loginDto.getUsername());
        log.info("[DIAG] Frontend password: length={}, first3chars={}",
                loginDto.getPassword() != null ? loginDto.getPassword().length() : 0,
                loginDto.getPassword() != null && loginDto.getPassword().length() >= 3
                        ? loginDto.getPassword().substring(0, 3) : "N/A");

        // 1. 根据用户名查询数据库用户
        SysUser sysUser = sysUserMapper.selectByUsername(loginDto.getUsername());
        if (sysUser == null) {
            log.error("[DIAG] User not found in DB: username={}", loginDto.getUsername());
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 打印数据库用户信息、加密后的密码哈希
        log.info("[DIAG] DB record found: id={}, username={}, status={}",
                sysUser.getId(), sysUser.getUsername(), sysUser.getStatus());
        log.info("[DIAG] DB stored password hash: {}", sysUser.getPassword());

        // 2. BCrypt 比对明文密码与库中加密哈希
        boolean match = passwordEncoder.matches(loginDto.getPassword(), sysUser.getPassword());
        log.info("[DIAG] passwordEncoder.matches() result: {} (true=pass, false=fail)", match);

        if (!match) {
            log.error("[DIAG] Password MISMATCH! Frontend password does NOT match the stored BCrypt hash.");
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 3. 校验账号状态：status=0 代表禁用
        if (sysUser.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }

        // 4. JWT工具生成登录令牌，携带用户ID、用户名载荷
        String token = jwtUtil.generateToken(sysUser.getId(), sysUser.getUsername());
        UserVo userVo = UserVo.fromEntity(sysUser); // 数据库实体转前端展示VO（过滤加密密码等敏感字段）

        // 使用CacheService缓存登录信息，带随机TTL防缓存雪崩
        String loginKey = CacheConstants.USER_LOGIN_KEY + sysUser.getId();
        cacheService.setWithRandomTtl(loginKey, userVo, CacheConstants.LOGIN_CACHE_TTL);

        // 5. Redis缓存1：登录态缓存，随机过期时间防止缓存雪崩
        String infoKey = CacheConstants.USER_INFO_KEY + sysUser.getId();
        cacheService.setWithRandomTtl(infoKey, userVo, CacheConstants.USER_INFO_TTL);

        // 6. 更新用户最后登录时间，写入数据库
        sysUser.setLastLoginTime(LocalDateTime.now());
        sysUserMapper.updateById(sysUser);

        log.info("用户登录成功：username={}, userId={}", sysUser.getUsername(), sysUser.getId());

        // 构建返回对象：携带token与用户信息，传给Controller返回前端
        return LoginVo.builder().token(token).user(userVo).build();
    }

    @Override
    public void logout(Long userId) {
        String loginKey = CacheConstants.USER_LOGIN_KEY + userId;
        String infoKey = CacheConstants.USER_INFO_KEY + userId;
        cacheService.delete(loginKey, infoKey);
        log.info("用户退出登录：userId={}", userId);
    }

    @Override
    public UserVo getCurrentUser(Long userId) {
        // 使用CacheService带空值缓存防护获取用户信息
        UserVo userVo = cacheService.getWithProtection(
                CacheConstants.USER_INFO_KEY + userId,
                UserVo.class,
                CacheConstants.USER_INFO_TTL,
                () -> {
                    SysUser sysUser = sysUserMapper.selectById(userId);
                    if (sysUser == null) {
                        throw new BusinessException(404, "用户不存在");
                    }
                    if (sysUser.getStatus() == 0) {
                        throw new BusinessException(403, "账号已被禁用");
                    }
                    return UserVo.fromEntity(sysUser);
                }
        );
        return userVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, ChangePasswordDto changePasswordDto) {
        SysUser sysUser = sysUserMapper.selectById(userId);
        if (sysUser == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (!passwordEncoder.matches(changePasswordDto.getOldPassword(), sysUser.getPassword())) {
            throw new BusinessException(400, "旧密码错误");
        }
        if (!changePasswordDto.getNewPassword().equals(changePasswordDto.getConfirmNewPassword())) {
            throw new BusinessException(400, "两次输入的新密码不一致");
        }
        if (passwordEncoder.matches(changePasswordDto.getNewPassword(), sysUser.getPassword())) {
            throw new BusinessException(400, "新密码不能与旧密码相同");
        }

        sysUser.setPassword(passwordEncoder.encode(changePasswordDto.getNewPassword()));
        sysUser.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(sysUser);

        // 清除登录缓存，强制重新登录
        cacheService.delete(
                CacheConstants.USER_LOGIN_KEY + userId,
                CacheConstants.USER_INFO_KEY + userId
        );

        log.info("用户修改密码成功：userId={}", userId);
    }
}