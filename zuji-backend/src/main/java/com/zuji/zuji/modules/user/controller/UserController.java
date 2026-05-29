package com.zuji.zuji.modules.user.controller;

import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.common.result.ResultCode;
import com.zuji.zuji.framework.security.UserContext;
import com.zuji.zuji.modules.user.client.WxApiClient;
import com.zuji.zuji.modules.user.dto.BindPhoneRequest;
import com.zuji.zuji.modules.user.dto.UserUpdateRequest;
import com.zuji.zuji.modules.user.entity.User;
import com.zuji.zuji.modules.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @author HY
 * @since 2026-05-24
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService  userService;
    private final WxApiClient  wxApiClient;

    @GetMapping("/info")
    public Result<User> getMyInfo() {
                Long userId = UserContext.getUserId();
                return Result.success(userService.getById(userId));
        }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid UserUpdateRequest req) {
        userService.updateProfile(UserContext.getUserId(), req);
        return Result.success(null);
    }

    /**
     * 通过微信授权绑定手机号（新版 code 方式）
     * 小程序端用 open-type="getPhoneNumber" 按钮获取 code，传到这里
     */
    @PostMapping("/bind-wx-phone")
    public Result<String> bindWxPhone(@RequestBody @Valid BindPhoneRequest req) {
        Long userId = UserContext.getUserId();
        if (userId == null) throw new BusinessException(ResultCode.UNAUTHORIZED);

        // 调微信接口解密手机号
        String phone = wxApiClient.getPhoneNumber(req.getCode());

        User u = new User().setId(userId).setPhone(phone);
        userService.updateById(u);
        return Result.success(phone);   // 把手机号返回给前端存储
    }

}
