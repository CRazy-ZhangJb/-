package com.coldclothes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.coldclothes.entity.Application;
import org.apache.ibatis.annotations.Mapper;

/**
 * 申请Mapper接口
 */
@Mapper
public interface ApplicationMapper extends BaseMapper<Application> {
}