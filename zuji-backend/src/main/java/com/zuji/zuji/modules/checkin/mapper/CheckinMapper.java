package com.zuji.zuji.modules.checkin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zuji.zuji.modules.checkin.entity.Checkin;
import com.zuji.zuji.modules.checkin.vo.HotCityVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface CheckinMapper extends BaseMapper<Checkin> {

    /**
     * 按城市分组统计打卡数，取 Top N
     */
    @Select("""
            SELECT city AS name,
                   COUNT(*) AS count,
                   MAX(cover_image) AS cover
            FROM checkin
            WHERE audit_status = 1 AND city IS NOT NULL AND city != ''
            GROUP BY city
            ORDER BY count DESC
            LIMIT #{limit}
            """)
    List<HotCityVO> selectHotCities(int limit);

    /**
     * 用户统计：纯 SQL 聚合，避免全量加载到内存
     * 返回 checkinCount / likeCount / commentCount / cityCount
     */
    @Select("""
            SELECT
                COUNT(*)                        AS checkinCount,
                COALESCE(SUM(like_count), 0)    AS likeCount,
                COALESCE(SUM(comment_count), 0) AS commentCount,
                COUNT(DISTINCT NULLIF(city,'')) AS cityCount
            FROM checkin
            WHERE user_id = #{userId}
            """)
    Map<String, Object> selectUserStats(@Param("userId") Long userId);

    // selectMapMarkers 已删除：改用 CheckinService 中 LambdaQueryWrapper.select() 列投影查询
}
