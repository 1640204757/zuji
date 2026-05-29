package com.zuji.zuji.modules.favorite.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zuji.zuji.modules.favorite.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}
