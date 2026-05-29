package com.zuji.zuji.modules.admin.controller;

import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.admin.dto.AdminLoginRequest;
import com.zuji.zuji.modules.admin.dto.ChangePasswordRequest;
import com.zuji.zuji.modules.admin.entity.Admin;
import com.zuji.zuji.modules.admin.service.AdminAuthService;
import com.zuji.zuji.modules.admin.vo.AdminLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "A1-管理员认证")
@RestController
@RequestMapping("/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    @Operation(summary = "管理员登录")
    @PostMapping("/login")
    public Result<AdminLoginVO> login(@RequestBody @Valid AdminLoginRequest req) {
        return Result.success(adminAuthService.login(req));
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        adminAuthService.logout();
        return Result.success(null);
    }

    @Operation(summary = "当前管理员信息")
    @GetMapping("/info")
    public Result<Admin> info() {
        return Result.success(adminAuthService.info());
    }

    @Operation(summary = "修改密码（修改后需重新登录）")
    @PostMapping("/change-password")
    public Result<Void> changePassword(@RequestBody @Valid ChangePasswordRequest req) {
        adminAuthService.changePassword(req);
        return Result.success(null);
    }
}
