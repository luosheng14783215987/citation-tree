package com.atlush.controller;

import com.atlush.common.Result;
import com.atlush.entity.User;
import com.atlush.entity.dto.LoginDTO;
import com.atlush.entity.dto.RegisterDTO;
import com.atlush.entity.vo.LoginVO;
import com.atlush.entity.vo.UserInfoVO;
import com.atlush.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 *
 * @author atlush
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "认证管理", description = "用户登录、注册、注销接口")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "注册新用户账号")
    public Result<User> register(
            @Parameter(description = "注册信息", required = true)
            @Valid @RequestBody RegisterDTO registerDTO) {
        User user = authService.register(registerDTO);
        log.info("用户注册成功，用户名: {}", user.getUsername());
        return Result.success("注册成功", user);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录，返回Token")
    public Result<LoginVO> login(
            @Parameter(description = "登录信息", required = true)
            @Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = authService.login(loginDTO);
        log.info("用户登录成功，用户名: {}", loginDTO.getUsername());
        return Result.success("登录成功", loginVO);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户注销", description = "注销当前登录用户")
    public Result<String> logout() {
        authService.logout();
        return Result.success("注销成功");
    }

    /**
     * 获取当前登录用户信息（包含角色和权限）
     *
     * @return 用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息，包括角色和权限")
    public Result<UserInfoVO> getCurrentUserInfo() {
        UserInfoVO userInfo = authService.getCurrentUserInfo();
        return Result.success(userInfo);
    }
}
