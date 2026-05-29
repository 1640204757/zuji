package com.zuji.zuji.modules.like.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("checkin_like")
public class CheckinLike {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long checkinId;
    private LocalDateTime createTime;
}
