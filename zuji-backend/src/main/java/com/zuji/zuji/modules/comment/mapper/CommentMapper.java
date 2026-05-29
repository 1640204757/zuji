package com.zuji.zuji.modules.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zuji.zuji.modules.comment.entity.Comment;
import com.zuji.zuji.modules.comment.vo.CommentReceivedVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    /** 别人评论了我的打卡（3 表 JOIN） → SQL 见 CommentMapper.xml */
    List<CommentReceivedVO> selectReceivedComments(
            @Param("myUserId") Long myUserId,
            @Param("limit")    int  limit);
}
