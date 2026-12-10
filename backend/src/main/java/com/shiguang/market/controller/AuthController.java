package com.shiguang.market.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shiguang.market.common.*;
import com.shiguang.market.config.JwtService;
import com.shiguang.market.dto.AuthDtos.*;
import com.shiguang.market.entity.User;
import com.shiguang.market.mapper.UserMapper;
import com.shiguang.market.service.LoginAttemptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

/**
 * 认证接口：注册、登录、当前用户与退出。
 * <p>AI 辅助生成：作者已阅读理解其逻辑，并对本类代码负责。</p>
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginAttemptService loginAttemptService;

    @PostMapping("/register")
    public ApiResponse<AuthResult> register(@Valid @RequestBody RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        String nickname = request.nickname().trim();
        if (find(email) != null) throw new BizException(409, "该邮箱已注册");
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setNickname(nickname);
        user.setRole("customer");
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return ApiResponse.ok(result(user));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResult> login(@Valid @RequestBody LoginRequest request) {
        loginAttemptService.checkLocked(request.email());
        User user = find(request.email());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            loginAttemptService.recordFailure(request.email());
            throw new BizException(401, "邮箱或密码错误");
        }
        loginAttemptService.recordSuccess(request.email());
        return ApiResponse.ok(result(user));
    }

    @GetMapping("/me")
    public ApiResponse<UserView> me(Authentication authentication) {
        User user = userMapper.selectById((Long) authentication.getPrincipal());
        if (user == null) throw new BizException(401, "登录状态已失效");
        return ApiResponse.ok(view(user));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() { return ApiResponse.ok(); }

    private User find(String email) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email.toLowerCase()));
    }
    private AuthResult result(User u) { return new AuthResult(jwtService.issue(u.getId(), u.getRole()), view(u)); }
    private UserView view(User u) { return new UserView(u.getId(), u.getEmail(), u.getNickname(), u.getRole(), u.getPhone()); }
}
