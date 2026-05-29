package com.zuji.zuji.modules.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.admin.vo.AdminUserVO;
import com.zuji.zuji.modules.user.entity.User;
import com.zuji.zuji.modules.user.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "A5-用户管理")
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserMapper userMapper;

    @Operation(summary = "搜索用户（按手机号或昵称）")
    @GetMapping("/search")
    public Result<List<AdminUserVO>> search(@RequestParam String keyword) {
        if (!StringUtils.hasText(keyword)) return Result.success(List.of());
        LambdaQueryWrapper<User> q = new LambdaQueryWrapper<User>()
                .like(User::getNickname, keyword)
                .or()
                .eq(User::getPhone, keyword)
                .last("LIMIT 50");
        return Result.success(userMapper.selectList(q).stream().map(this::toVO).collect(Collectors.toList()));
    }

    @Operation(summary = "设置/取消管理员（按手机号）")
    @PostMapping("/set-admin-by-phone")
    public Result<Void> setAdminByPhone(@RequestParam String phone,
                                         @RequestParam(defaultValue = "true") boolean isAdmin) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null) throw new BusinessException("该手机号对应用户不存在");
        user.setIsAdmin(isAdmin ? 1 : 0);
        userMapper.updateById(user);
        return Result.success(null);
    }

    @Operation(summary = "设置/取消管理员（按用户ID）")
    @PutMapping("/{id}/set-admin")
    public Result<Void> setAdmin(@PathVariable Long id,
                                  @RequestParam(defaultValue = "true") boolean isAdmin) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");
        user.setIsAdmin(isAdmin ? 1 : 0);
        userMapper.updateById(user);
        return Result.success(null);
    }

    private AdminUserVO toVO(User u) {
        AdminUserVO vo = new AdminUserVO();
        vo.setId(u.getId());
        vo.setNickname(u.getNickname());
        vo.setAvatar(u.getAvatar());
        vo.setPhone(u.getPhone());
        vo.setIsAdmin(u.getIsAdmin() != null && u.getIsAdmin() == 1);
        vo.setLastLoginTime(u.getLastLoginTime() != null ? u.getLastLoginTime().toString() : null);
        return vo;
    }
}
