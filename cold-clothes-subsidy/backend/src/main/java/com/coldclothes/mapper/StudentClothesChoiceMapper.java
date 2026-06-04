package com.coldclothes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.coldclothes.entity.StudentClothesChoice;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学生衣服选择Mapper接口
 */
@Mapper
public interface StudentClothesChoiceMapper extends BaseMapper<StudentClothesChoice> {
}