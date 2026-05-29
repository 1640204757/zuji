package com.zuji.zuji.modules.geo.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.config.properties.AmapProperties;
import com.zuji.zuji.modules.geo.dto.AmapTextSearchResponse;
import com.zuji.zuji.modules.geo.vo.GeoSearchVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeoService {

    /** 高德 POI 搜索结果缓存 10 分钟（地名不常变） */
    private static final long CACHE_TTL_SECONDS = 600;
    private static final String CACHE_PREFIX    = "geo:search:";

    private final AmapProperties amap;
    private final RestClient     restClient;
    private final RedisTemplate<String, Object> redis;
    private final ObjectMapper   objectMapper;

    /**
     * 关键词地理编码（POI 搜索），带 Redis 缓存
     */
    public List<GeoSearchVO> search(String keyword, String city) {
        if (!StringUtils.hasText(keyword)) return Collections.emptyList();

        if (!StringUtils.hasText(amap.getKey())) {
            log.warn("amap.key 未配置，跳过高德地理编码。请去 https://lbs.amap.com 申请并填到 application.yml");
            return Collections.emptyList();
        }

        // ── 1. 读 Redis 缓存 ──────────────────────────────────────────────
        String cacheKey = CACHE_PREFIX + keyword.trim() + ":" + (city == null ? "" : city.trim());
        Object cached = redis.opsForValue().get(cacheKey);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached.toString(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, GeoSearchVO.class));
            } catch (Exception e) {
                log.warn("geo cache deserialize failed, re-fetching: {}", e.getMessage());
            }
        }

        // ── 2. 调高德 API ─────────────────────────────────────────────────
        try {
            AmapTextSearchResponse resp = restClient.get()
                    .uri(amap.getPlaceUrl() + "?keywords={k}&city={c}&key={key}&offset=20&page=1&extensions=base",
                            keyword,
                            city == null ? "" : city,
                            amap.getKey())
                    .retrieve()
                    .body(AmapTextSearchResponse.class);

            if (resp == null || !"1".equals(resp.getStatus()) || resp.getPois() == null) {
                log.warn("amap 返回异常: {}", resp);
                return Collections.emptyList();
            }

            List<GeoSearchVO> result = resp.getPois().stream().map(p -> {
                GeoSearchVO v = new GeoSearchVO();
                v.setName(p.getName());
                v.setAddress(p.getAddress());
                v.setCity(p.getCityname());
                v.setType(p.getTypecode());
                if (StringUtils.hasText(p.getLocation()) && p.getLocation().contains(",")) {
                    String[] arr = p.getLocation().split(",");
                    v.setLongitude(new BigDecimal(arr[0]));
                    v.setLatitude(new BigDecimal(arr[1]));
                }
                return v;
            }).toList();

            // ── 3. 写缓存 ─────────────────────────────────────────────────
            try {
                String json = objectMapper.writeValueAsString(result);
                redis.opsForValue().set(cacheKey, json, CACHE_TTL_SECONDS, TimeUnit.SECONDS);
            } catch (Exception e) {
                log.warn("geo cache write failed: {}", e.getMessage());
            }

            return result;

        } catch (Exception e) {
            log.error("调用高德地理编码失败: ", e);
            throw new BusinessException("地理搜索失败：" + e.getMessage());
        }
    }
}
