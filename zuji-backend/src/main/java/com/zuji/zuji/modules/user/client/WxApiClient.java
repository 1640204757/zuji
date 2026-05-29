package com.zuji.zuji.modules.user.client;

import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.config.properties.WxProperties;
import com.zuji.zuji.modules.user.dto.WxAccessTokenResponse;
import com.zuji.zuji.modules.user.dto.WxPhoneResponse;
import com.zuji.zuji.modules.user.dto.WxSessionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * 微信小程序 API 客户端
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WxApiClient {

    private static final String TOKEN_URL =
            "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid={a}&secret={s}";
    private static final String PHONE_URL =
            "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token={t}";

    private final WxProperties wx;
    private final RestClient   restClient;

    /** access_token 内存缓存（单机足够，多实例可改 Redis） */
    private volatile String cachedToken  = null;
    private volatile long   tokenExpiry  = 0L;

    // ── code2Session ──────────────────────────────────────────────────────
    public WxSessionResponse code2Session(String code) {
        WxSessionResponse resp = restClient.get()
                .uri(wx.getLoginUrl() + "?appid={a}&secret={s}&js_code={c}&grant_type=authorization_code",
                        wx.getAppid(), wx.getSecret(), code)
                .retrieve()
                .body(WxSessionResponse.class);

        log.info("微信 code2Session 响应: {}", resp);

        if (resp == null) throw new BusinessException("微信登录失败：响应为空");
        if (resp.getOpenid() == null)
            throw new BusinessException("微信登录失败：errcode=" + resp.getErrcode()
                    + ", errmsg=" + resp.getErrmsg());
        return resp;
    }

    // ── access_token（带本地缓存，提前 5 min 刷新） ──────────────────────
    public String getAccessToken() {
        long now = System.currentTimeMillis();
        if (cachedToken != null && now < tokenExpiry) {
            return cachedToken;
        }
        WxAccessTokenResponse resp = restClient.get()
                .uri(TOKEN_URL, wx.getAppid(), wx.getSecret())
                .retrieve()
                .body(WxAccessTokenResponse.class);

        if (resp == null || resp.getAccessToken() == null) {
            throw new BusinessException("获取微信 access_token 失败");
        }
        if (resp.getErrcode() != null && resp.getErrcode() != 0) {
            throw new BusinessException("获取微信 access_token 失败: " + resp.getErrmsg());
        }
        cachedToken = resp.getAccessToken();
        // expires_in 秒，提前 5 min(300s) 刷新
        tokenExpiry = now + (resp.getExpiresIn() - 300) * 1000L;
        log.info("微信 access_token 已刷新，有效期约 {}s", resp.getExpiresIn() - 300);
        return cachedToken;
    }

    // ── 通过 code 获取手机号（新版 API，2021 年后推荐）────────────────────
    public String getPhoneNumber(String phoneCode) {
        String token = getAccessToken();
        WxPhoneResponse resp = restClient.post()
                .uri(PHONE_URL, token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("code", phoneCode))
                .retrieve()
                .body(WxPhoneResponse.class);

        if (resp == null) throw new BusinessException("获取手机号失败：响应为空");
        if (resp.getErrcode() != null && resp.getErrcode() != 0)
            throw new BusinessException("获取手机号失败：" + resp.getErrmsg());
        if (resp.getPhoneInfo() == null)
            throw new BusinessException("获取手机号失败：phone_info 为空");

        return resp.getPhoneInfo().getPurePhoneNumber();
    }
}
