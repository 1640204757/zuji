package com.zuji.zuji.modules.user.controller;

import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.user.dto.LoginRequest;
import com.zuji.zuji.modules.user.service.AuthService;
import com.zuji.zuji.modules.user.vo.LoginVo;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/24 01:46
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "01-认证")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/wx-login")
    public Result<LoginVo> wxLogin(@RequestBody @Valid LoginRequest req) {
        return Result.success(authService.wxLogin(req.getCode()));
    }
}
