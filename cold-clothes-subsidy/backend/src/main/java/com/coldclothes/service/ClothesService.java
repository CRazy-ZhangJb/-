package com.coldclothes.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coldclothes.entity.ClothesSize;
import com.coldclothes.entity.ClothesStyle;
import com.coldclothes.entity.StudentClothesChoice;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 衣服Service接口
 */
public interface ClothesService {

    /**
     * 添加款式
     */
    void addStyle(ClothesStyle style);

    /**
     * 修改款式
     */
    void updateStyle(ClothesStyle style);

    /**
     * 删除款式
     */
    void deleteStyle(Long id);

    /**
     * 获取款式列表
     */
    List<ClothesStyle> getStyleList(Integer gender);

    /**
     * 获取款式详情(含尺码)
     */
    Map<String, Object> getStyleDetail(Long id);

    /**
     * 上传款式图片
     */
    String uploadStyleImage(MultipartFile file);

    /**
     * 添加尺码
     */
    void addSize(ClothesSize size);

    /**
     * 删除尺码
     */
    void deleteSize(Long id);

    /**
     * 获取尺码列表
     */
    List<ClothesSize> getSizeList(Long styleId);

    /**
     * 学生选择衣服
     */
    void chooseClothes(Long applicationId, Long styleId, Long sizeId, Long studentId);

    /**
     * 学生修改选择
     */
    void updateChoice(Long applicationId, Long styleId, Long sizeId, Long studentId);

    /**
     * 管理员修改学生选择
     */
    void adminUpdateChoice(Long choiceId, Long styleId, Long sizeId);

    /**
     * 获取学生选择详情
     */
    StudentClothesChoice getStudentChoice(Long applicationId);

    /**
     * 统计报表 - 按款式、性别、尺码统计
     */
    List<Map<String, Object>> getStatistics(Long batchId);

    /**
     * 统计报表 - 按学院统计
     */
    List<Map<String, Object>> getCollegeStatistics(Long batchId);
}