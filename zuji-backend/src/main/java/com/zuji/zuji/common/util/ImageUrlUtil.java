package com.zuji.zuji.common.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 图片 URL 变换工具（基于 wsrv.nl 公共图片处理服务）
 * 文档：https://wsrv.nl/docs/
 *
 * 用于地图 marker 头像：原图 → 圆形裁切 → 白色背景 → 等价于"白边圆头像"
 * 实际部署到生产环境前建议自建图床或 OSS 处理函数，避免依赖第三方。
 */
public class ImageUrlUtil {

    private ImageUrlUtil() {}

    /**
     * 转换为圆形头像 URL（96x96，居中裁切）
     */
    public static String toCircleAvatar(String originUrl) {
        if (originUrl == null || originUrl.isBlank()) return null;
        String encoded = URLEncoder.encode(originUrl, StandardCharsets.UTF_8);
        return "https://wsrv.nl/?url=" + encoded
                + "&w=96&h=96&fit=cover&mask=circle";
    }
}
