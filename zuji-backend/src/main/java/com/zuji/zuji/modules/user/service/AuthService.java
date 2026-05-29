package com.zuji.zuji.modules.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.zuji.zuji.config.properties.JwtProperties;
import com.zuji.zuji.framework.security.JwtUtil;
import com.zuji.zuji.modules.user.client.WxApiClient;
import com.zuji.zuji.modules.user.entity.User;
import com.zuji.zuji.modules.user.mapper.UserMapper;
import com.zuji.zuji.modules.user.vo.LoginVo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/24 01:34
 */
@Service
@RequiredArgsConstructor
public class AuthService {
    private final WxApiClient wxApiClient;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redis;
    private final JwtProperties jwtProps;

    public LoginVo wxLogin(String code) {
        // 换openid
        String openid = wxApiClient.code2Session(code).getOpenid();

        // 查或键用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getOpenid, openid));
        if (user == null) {
            user = new User().setOpenid(openid)
                    .setNickname("微信用户")
                    .setStatus((byte) 1);
            userMapper.insert(user);  // 回填 id
        }
        // 更新登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 生成 token + 写redis
        String token = jwtUtil.generate(user.getId());
        redis.opsForValue().set("token:" + user.getId(), token, jwtProps.getTtl());

        return new LoginVo(token,user);
    }
}
