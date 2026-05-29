package com.zuji.zuji.modules.user.mapper;

import com.zuji.zuji.modules.user.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author HY
 * @since 2026-05-24
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}
