package com.coldclothes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.coldclothes.entity.ClothesStyle;
import org.apache.ibatis.annotations.Mapper;

/**
 * 衣服款式Mapper接口
 */
@Mapper
public interface ClothesStyleMapper extends BaseMapper<ClothesStyle> {
}