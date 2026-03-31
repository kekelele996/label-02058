package com.campus.logistics.controller;

import com.campus.logistics.common.Result;
import com.campus.logistics.dto.LoginRequest;
import com.campus.logistics.dto.LoginResponse;
import com.campus.logistics.dto.PasswordRequest;
import com.campus.logistics.entity.User;
import com.campus.logistics.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("登出成功", null);
    }

    @GetMapping("/info")
    public Result<User> getCurrentUserInfo() {
        return Result.success(authService.getCurrentUserInfo());
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordRequest request) {
        authService.changePassword(request);
        return Result.success("密码修改成功", null);
    }
}
