package com.shanhai.tourism.auth.controller;

import com.shanhai.tourism.auth.dto.LoginRequest;
import com.shanhai.tourism.auth.dto.LoginResponse;
import com.shanhai.tourism.auth.dto.RegisterRequest;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.auth.service.UserService;
import com.shanhai.tourism.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Tag(name = "用户认证", description = "用户注册、登录相关接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @Operation(summary = "用户注册", description = "注册新用户账号")
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        return Result.success("注册成功", user);
    }

    @Operation(summary = "用户登录", description = "用户登录获取token")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return Result.success("登录成功", response);
    }

    @Operation(summary = "获取当前用户信息", description = "根据token获取当前登录用户的详细信息")
    @GetMapping("/current")
    public Result<LoginResponse.UserInfo> getCurrentUser() {
        LoginResponse.UserInfo userInfo = userService.getCurrentUserInfo();
        return Result.success(userInfo);
    }

    @Operation(summary = "退出登录", description = "用户退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        // 前端清除token即可，后端无需处理
        return Result.success("退出登录成功", null);
    }
}
