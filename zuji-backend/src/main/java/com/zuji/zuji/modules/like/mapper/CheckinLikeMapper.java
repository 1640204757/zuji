package com.zuji.zuji.modules.like.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zuji.zuji.modules.like.entity.CheckinLike;
import com.zuji.zuji.modules.like.vo.MyLikedVO;
import com.zuji.zuji.modules.like.vo.ReceivedLikeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 简单 CRUD 由 MyBatis-Plus BaseMapper 提供；
 * 需要多表 JOIN 的复杂查询定义在 CheckinLikeMapper.xml
 */
@Mapper
public interface CheckinLikeMapper extends BaseMapper<CheckinLike> {

    /** 别人赞了我的打卡（3 表 JOIN） → SQL 见 CheckinLikeMapper.xml */
    List<ReceivedLikeVO> selectReceivedLikes(
            @Param("myUserId") Long myUserId,
            @Param("limit")    int  limit);

    /** 我点赞过的打卡，分页 → SQL 见 CheckinLikeMapper.xml */
    List<MyLikedVO> selectMyLiked(
            @Param("userId") Long userId,
            @Param("limit")  int  limit,
            @Param("offset") int  offset);
}

