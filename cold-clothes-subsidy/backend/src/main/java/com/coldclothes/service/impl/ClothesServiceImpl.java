package com.coldclothes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.coldclothes.entity.*;
import com.coldclothes.mapper.*;
import com.coldclothes.service.ClothesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClothesServiceImpl implements ClothesService {

    private final ClothesStyleMapper clothesStyleMapper;
    private final ClothesSizeMapper clothesSizeMapper;
    private final StudentClothesChoiceMapper studentClothesChoiceMapper;
    private final ApplicationMapper applicationMapper;
    private final StudentMapper studentMapper;

    @Value("${file.upload-path}")
    private String uploadPath;

    // ==================== 款式CRUD ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addStyle(ClothesStyle style) {
        style.setDeleted(0);
        style.setStatus(1);
        style.setCreateTime(LocalDateTime.now());
        style.setUpdateTime(LocalDateTime.now());
        clothesStyleMapper.insert(style);
        log.info("添加款式成功: styleName={}", style.getStyleName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStyle(ClothesStyle style) {
        ClothesStyle existing = clothesStyleMapper.selectById(style.getId());
        if (existing == null) {
            throw new RuntimeException("款式不存在");
        }
        style.setUpdateTime(LocalDateTime.now());
        clothesStyleMapper.updateById(style);
        log.info("修改款式成功: styleId={}", style.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStyle(Long id) {
        ClothesStyle style = clothesStyleMapper.selectById(id);
        if (style == null) {
            throw new RuntimeException("款式不存在");
        }
        clothesStyleMapper.deleteById(id);
        // 同时删除该款式下的所有尺码
        LambdaQueryWrapper<ClothesSize> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClothesSize::getStyleId, id);
        clothesSizeMapper.delete(wrapper);
        log.info("删除款式成功: styleId={}", id);
    }

    @Override
    public List<ClothesStyle> getStyleList(Integer gender) {
        LambdaQueryWrapper<ClothesStyle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClothesStyle::getDeleted, 0)
               .eq(ClothesStyle::getStatus, 1);
        if (gender != null) {
            wrapper.and(w -> w.eq(ClothesStyle::getGender, gender)
                              .or()
                              .eq(ClothesStyle::getGender, 3)); // 3-通用
        }
        wrapper.orderByAsc(ClothesStyle::getCreateTime);
        return clothesStyleMapper.selectList(wrapper);
    }

    @Override
    public Map<String, Object> getStyleDetail(Long id) {
        ClothesStyle style = clothesStyleMapper.selectById(id);
        if (style == null) {
            throw new RuntimeException("款式不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("style", style);
        
        // 获取该款式下的所有尺码
        LambdaQueryWrapper<ClothesSize> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClothesSize::getStyleId, id)
               .eq(ClothesSize::getDeleted, 0)
               .orderByAsc(ClothesSize::getSortOrder);
        List<ClothesSize> sizes = clothesSizeMapper.selectList(wrapper);
        result.put("sizes", sizes);
        
        return result;
    }

    // ==================== 图片上传 ====================

    @Override
    public String uploadStyleImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }
        
        // 创建上传目录
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID().toString() + extension;
        
        try {
            file.transferTo(new File(uploadPath + fileName));
            log.info("图片上传成功: fileName={}", fileName);
            return "/uploads/" + fileName;
        } catch (IOException e) {
            log.error("图片上传失败", e);
            throw new RuntimeException("图片上传失败: " + e.getMessage());
        }
    }

    // ==================== 尺码CRUD ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSize(ClothesSize size) {
        // 验证款式是否存在
        ClothesStyle style = clothesStyleMapper.selectById(size.getStyleId());
        if (style == null) {
            throw new RuntimeException("款式不存在");
        }
        
        // 检查尺码是否重复
        LambdaQueryWrapper<ClothesSize> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClothesSize::getStyleId, size.getStyleId())
               .eq(ClothesSize::getSizeName, size.getSizeName())
               .eq(ClothesSize::getDeleted, 0);
        if (clothesSizeMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("该款式下已存在相同尺码");
        }
        
        size.setDeleted(0);
        size.setCreateTime(LocalDateTime.now());
        clothesSizeMapper.insert(size);
        log.info("添加尺码成功: styleId={}, sizeName={}", size.getStyleId(), size.getSizeName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSize(Long id) {
        ClothesSize size = clothesSizeMapper.selectById(id);
        if (size == null) {
            throw new RuntimeException("尺码不存在");
        }
        clothesSizeMapper.deleteById(id);
        log.info("删除尺码成功: sizeId={}", id);
    }

    @Override
    public List<ClothesSize> getSizeList(Long styleId) {
        LambdaQueryWrapper<ClothesSize> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClothesSize::getStyleId, styleId)
               .eq(ClothesSize::getDeleted, 0)
               .orderByAsc(ClothesSize::getSortOrder);
        return clothesSizeMapper.selectList(wrapper);
    }

    // ==================== 学生选择衣服 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void chooseClothes(Long applicationId, Long styleId, Long sizeId, Long studentId) {
        // 验证申请是否存在且通过审核
        Application application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new RuntimeException("申请记录不存在");
        }
        if (!application.getStudentId().equals(studentId)) {
            throw new RuntimeException("无权操作此申请");
        }
        if (application.getFinalStatus() != 3) {
            throw new RuntimeException("申请尚未通过学校审核，无法选择衣服");
        }

        // 验证款式是否存在且启用，款式性别与学生性别匹配
        ClothesStyle style = clothesStyleMapper.selectById(styleId);
        if (style == null || style.getDeleted() != 0 || style.getStatus() != 1) {
            throw new RuntimeException("款式不存在或已禁用");
        }
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new RuntimeException("学生信息不存在");
        }
        if (style.getGender() != null && style.getGender() != 3 && !style.getGender().equals(student.getGender())) {
            throw new RuntimeException("款式性别不匹配，请选择适合您的款式");
        }

        // 验证尺码是否存在
        ClothesSize size = clothesSizeMapper.selectById(sizeId);
        if (size == null || size.getDeleted() != 0) {
            throw new RuntimeException("尺码不存在");
        }
        if (!size.getStyleId().equals(styleId)) {
            throw new RuntimeException("尺码与款式不匹配");
        }

        // 检查是否已选择
        LambdaQueryWrapper<StudentClothesChoice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentClothesChoice::getApplicationId, applicationId)
               .eq(StudentClothesChoice::getDeleted, 0);
        if (studentClothesChoiceMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("该申请已选择衣服，请使用修改功能");
        }

        // 创建选择记录
        StudentClothesChoice choice = new StudentClothesChoice();
        choice.setApplicationId(applicationId);
        choice.setBatchId(application.getBatchId());
        choice.setStudentId(studentId);
        choice.setStudentNo(student.getStudentNo());
        choice.setStudentName(student.getName());
        choice.setGender(student.getGender());
        choice.setCollegeId(student.getCollegeId());
        choice.setCollegeName(student.getCollegeName());
        choice.setStyleId(styleId);
        choice.setStyleName(style.getStyleName());
        choice.setStyleCode(style.getStyleCode());
        choice.setSizeId(sizeId);
        choice.setSizeName(size.getSizeName());
        choice.setDeleted(0);
        choice.setCreateTime(LocalDateTime.now());
        choice.setUpdateTime(LocalDateTime.now());

        studentClothesChoiceMapper.insert(choice);
        log.info("学生选择衣服成功: studentId={}, styleId={}, sizeId={}", studentId, styleId, sizeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateChoice(Long applicationId, Long styleId, Long sizeId, Long studentId) {
        // 验证申请是否存在
        Application application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new RuntimeException("申请记录不存在");
        }
        if (!application.getStudentId().equals(studentId)) {
            throw new RuntimeException("无权操作此申请");
        }
        if (application.getFinalStatus() != 3) {
            throw new RuntimeException("申请尚未通过学校审核，无法修改选择");
        }
        
        // 验证款式是否存在且启用
        ClothesStyle style = clothesStyleMapper.selectById(styleId);
        if (style == null || style.getDeleted() != 0 || style.getStatus() != 1) {
            throw new RuntimeException("款式不存在或已禁用");
        }
        
        // 验证尺码是否存在
        ClothesSize size = clothesSizeMapper.selectById(sizeId);
        if (size == null || size.getDeleted() != 0) {
            throw new RuntimeException("尺码不存在");
        }
        if (!size.getStyleId().equals(styleId)) {
            throw new RuntimeException("尺码与款式不匹配");
        }
        
        // 获取选择记录
        LambdaQueryWrapper<StudentClothesChoice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentClothesChoice::getApplicationId, applicationId)
               .eq(StudentClothesChoice::getDeleted, 0);
        StudentClothesChoice choice = studentClothesChoiceMapper.selectOne(wrapper);
        if (choice == null) {
            throw new RuntimeException("未找到选择记录，请先选择衣服");
        }
        
        // 更新选择
        choice.setStyleId(styleId);
        choice.setStyleName(style.getStyleName());
        choice.setStyleCode(style.getStyleCode());
        choice.setSizeId(sizeId);
        choice.setSizeName(size.getSizeName());
        choice.setUpdateTime(LocalDateTime.now());
        
        studentClothesChoiceMapper.updateById(choice);
        log.info("学生修改选择成功: applicationId={}, styleId={}, sizeId={}", applicationId, styleId, sizeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminUpdateChoice(Long choiceId, Long styleId, Long sizeId) {
        // 获取选择记录
        StudentClothesChoice choice = studentClothesChoiceMapper.selectById(choiceId);
        if (choice == null) {
            throw new RuntimeException("选择记录不存在");
        }
        
        // 验证款式是否存在且启用
        ClothesStyle style = clothesStyleMapper.selectById(styleId);
        if (style == null || style.getDeleted() != 0 || style.getStatus() != 1) {
            throw new RuntimeException("款式不存在或已禁用");
        }
        
        // 验证尺码是否存在
        ClothesSize size = clothesSizeMapper.selectById(sizeId);
        if (size == null || size.getDeleted() != 0) {
            throw new RuntimeException("尺码不存在");
        }
        if (!size.getStyleId().equals(styleId)) {
            throw new RuntimeException("尺码与款式不匹配");
        }
        
        // 更新选择
        choice.setStyleId(styleId);
        choice.setStyleName(style.getStyleName());
        choice.setStyleCode(style.getStyleCode());
        choice.setSizeId(sizeId);
        choice.setSizeName(size.getSizeName());
        choice.setUpdateTime(LocalDateTime.now());
        
        studentClothesChoiceMapper.updateById(choice);
        log.info("管理员修改选择成功: choiceId={}, styleId={}, sizeId={}", choiceId, styleId, sizeId);
    }

    @Override
    public StudentClothesChoice getStudentChoice(Long applicationId) {
        LambdaQueryWrapper<StudentClothesChoice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentClothesChoice::getApplicationId, applicationId)
               .eq(StudentClothesChoice::getDeleted, 0);
        return studentClothesChoiceMapper.selectOne(wrapper);
    }

    // ==================== 统计报表 ====================

    @Override
    public List<Map<String, Object>> getStatistics(Long batchId) {
        List<Map<String, Object>> statistics = new ArrayList<>();
        
        // 获取该批次的所有选择记录
        LambdaQueryWrapper<StudentClothesChoice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentClothesChoice::getBatchId, batchId)
               .eq(StudentClothesChoice::getDeleted, 0);
        List<StudentClothesChoice> choices = studentClothesChoiceMapper.selectList(wrapper);
        
        // 按款式统计
        Map<Long, List<StudentClothesChoice>> byStyle = choices.stream()
                .collect(Collectors.groupingBy(StudentClothesChoice::getStyleId));
        
        for (Map.Entry<Long, List<StudentClothesChoice>> entry : byStyle.entrySet()) {
            ClothesStyle style = clothesStyleMapper.selectById(entry.getKey());
            if (style == null) continue;
            
            // 按性别统计
            Map<Integer, List<StudentClothesChoice>> byGender = entry.getValue().stream()
                    .collect(Collectors.groupingBy(StudentClothesChoice::getGender));
            
            for (Map.Entry<Integer, List<StudentClothesChoice>> genderEntry : byGender.entrySet()) {
                // 按尺码统计
                Map<String, List<StudentClothesChoice>> bySize = genderEntry.getValue().stream()
                        .collect(Collectors.groupingBy(StudentClothesChoice::getSizeName));
                
                for (Map.Entry<String, List<StudentClothesChoice>> sizeEntry : bySize.entrySet()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("styleId", style.getId());
                    item.put("styleName", style.getStyleName());
                    item.put("styleCode", style.getStyleCode());
                    item.put("gender", genderEntry.getKey());
                    item.put("genderName", genderEntry.getKey() == 1 ? "男" : "女");
                    item.put("sizeName", sizeEntry.getKey());
                    item.put("count", sizeEntry.getValue().size());
                    statistics.add(item);
                }
            }
        }
        
        return statistics;
    }

    @Override
    public List<Map<String, Object>> getCollegeStatistics(Long batchId) {
        List<Map<String, Object>> statistics = new ArrayList<>();
        
        // 获取该批次的所有选择记录
        LambdaQueryWrapper<StudentClothesChoice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentClothesChoice::getBatchId, batchId)
               .eq(StudentClothesChoice::getDeleted, 0);
        List<StudentClothesChoice> choices = studentClothesChoiceMapper.selectList(wrapper);
        
        // 按学院统计
        Map<Long, List<StudentClothesChoice>> byCollege = choices.stream()
                .collect(Collectors.groupingBy(StudentClothesChoice::getCollegeId));
        
        for (Map.Entry<Long, List<StudentClothesChoice>> entry : byCollege.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("collegeId", entry.getKey());
            item.put("collegeName", entry.getValue().get(0).getCollegeName());
            item.put("total", entry.getValue().size());
            
            // 按款式统计
            Map<Long, Long> styleCount = entry.getValue().stream()
                    .collect(Collectors.groupingBy(StudentClothesChoice::getStyleId, Collectors.counting()));
            item.put("styleCount", styleCount);
            
            // 按尺码统计
            Map<String, Long> sizeCount = entry.getValue().stream()
                    .collect(Collectors.groupingBy(StudentClothesChoice::getSizeName, Collectors.counting()));
            item.put("sizeCount", sizeCount);
            
            statistics.add(item);
        }
        
        return statistics;
    }
}