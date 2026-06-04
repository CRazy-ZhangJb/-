package com.coldclothes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.coldclothes.entity.Batch;
import org.apache.ibatis.annotations.Mapper;

/**
 * 批次Mapper接口
 */
@Mapper
public interface BatchMapper extends BaseMapper<Batch> {
}