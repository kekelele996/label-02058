package com.campus.logistics.service;

import com.campus.logistics.common.BusinessException;
import com.campus.logistics.dto.LoginRequest;
import com.campus.logistics.dto.LoginResponse;
import com.campus.logistics.dto.PasswordRequest;
import com.campus.logistics.entity.User;
import com.campus.logistics.mapper.UserMapper;
import com.campus.logistics.security.JwtTokenProvider;
import com.campus.logistics.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = tokenProvider.generateToken(user.getId(), user.getUsername(), user.getRoleCode());
        log.info("用户 {} 登录成功", user.getUsername());

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .roleCode(user.getRoleCode())
                .roleName(user.getRoleName())
                .build();
    }

    public User getCurrentUserInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        return userMapper.selectUserById(userId);
    }

    public void changePassword(PasswordRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userMapper.selectById(userId);
        
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(updateUser);
        
        log.info("用户 {} 修改密码成功", user.getUsername());
    }
}
