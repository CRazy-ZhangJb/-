package com.coldclothes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.coldclothes.entity.ClothesSize;
import org.apache.ibatis.annotations.Mapper;

/**
 * 尺码Mapper接口
 */
@Mapper
public interface ClothesSizeMapper extends BaseMapper<ClothesSize> {
}