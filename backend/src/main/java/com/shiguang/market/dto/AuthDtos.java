package com.shiguang.market.dto;

import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() {}
    public record RegisterRequest(
        @Email(message = "邮箱格式不正确") @NotBlank(message = "邮箱不能为空") String email,
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,32}$", message = "密码需为8-32位且同时包含字母和数字") String password,
        @NotBlank(message = "昵称不能为空") @Size(max = 20, message = "昵称不能超过20个字符") String nickname
    ) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record AuthResult(String token, UserView user) {}
    public record UserView(Long id, String email, String nickname, String role, String phone) {}
}

