package com.coldclothes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coldclothes.dto.BatchDTO;
import com.coldclothes.entity.Batch;
import com.coldclothes.mapper.BatchMapper;
import com.coldclothes.service.BatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 批次Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchServiceImpl implements BatchService {

    private final BatchMapper batchMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBatch(BatchDTO dto, Long userId) {
        Batch batch = new Batch();
        BeanUtils.copyProperties(dto, batch);
        batch.setCreateBy(userId);
        
        // 根据当前时间设置状态
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(dto.getApplyStartTime())) {
            batch.setStatus(0); // 未开始
        } else if (now.isAfter(dto.getApplyEndTime())) {
            batch.setStatus(2); // 已结束
        } else {
            batch.setStatus(1); // 进行中
        }
        
        batchMapper.insert(batch);
        log.info("创建批次成功: {}", batch.getBatchName());
        return batch.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBatch(BatchDTO dto) {
        Batch batch = batchMapper.selectById(dto.getId());
        if (batch == null) {
            throw new RuntimeException("批次不存在");
        }
        BeanUtils.copyProperties(dto, batch);
        
        // 重新计算状态
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(dto.getApplyStartTime())) {
            batch.setStatus(0);
        } else if (now.isAfter(dto.getApplyEndTime())) {
            batch.setStatus(2);
        } else {
            batch.setStatus(1);
        }
        
        batchMapper.updateById(batch);
        log.info("更新批次成功: {}", batch.getBatchName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(Long id) {
        batchMapper.deleteById(id);
        log.info("删除批次成功: {}", id);
    }

    @Override
    public Batch getBatchDetail(Long id) {
        return batchMapper.selectById(id);
    }

    @Override
    public Page<Batch> getBatchPage(int pageNum, int pageSize, String keyword) {
        Page<Batch> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Batch> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Batch::getBatchName, keyword)
                   .or()
                   .like(Batch::getAcademicYear, keyword);
        }
        wrapper.orderByDesc(Batch::getCreateTime);
        return batchMapper.selectPage(page, wrapper);
    }

    @Override
    public List<Batch> getCurrentBatches() {
        LambdaQueryWrapper<Batch> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Batch::getStatus, 1)
               .or()
               .eq(Batch::getStatus, 0);
        wrapper.orderByDesc(Batch::getCreateTime);
        return batchMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void extendApplyEndTime(Long batchId, LocalDateTime newEndTime) {
        Batch batch = batchMapper.selectById(batchId);
        if (batch == null) {
            throw new RuntimeException("批次不存在");
        }
        batch.setApplyEndTime(newEndTime);
        
        // 重新计算状态
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(newEndTime)) {
            batch.setStatus(2);
        } else {
            batch.setStatus(1);
        }
        
        batchMapper.updateById(batch);
        log.info("延长批次申请截止时间成功: batchId={}, newEndTime={}", batchId, newEndTime);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void extendRegisterEndTime(Long batchId, LocalDateTime newEndTime) {
        Batch batch = batchMapper.selectById(batchId);
        if (batch == null) {
            throw new RuntimeException("批次不存在");
        }
        batch.setRegisterEndTime(newEndTime);
        batchMapper.updateById(batch);
        log.info("延长批次登记截止时间成功: batchId={}, newEndTime={}", batchId, newEndTime);
    }
}