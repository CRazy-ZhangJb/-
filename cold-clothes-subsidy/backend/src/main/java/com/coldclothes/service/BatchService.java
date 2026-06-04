package com.coldclothes.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coldclothes.dto.BatchDTO;
import com.coldclothes.entity.Batch;

import java.util.List;

/**
 * 批次Service接口
 */
public interface BatchService {

    /**
     * 创建批次
     */
    Long createBatch(BatchDTO dto, Long userId);

    /**
     * 修改批次
     */
    void updateBatch(BatchDTO dto);

    /**
     * 删除批次
     */
    void deleteBatch(Long id);

    /**
     * 获取批次详情
     */
    Batch getBatchDetail(Long id);

    /**
     * 分页查询批次列表
     */
    Page<Batch> getBatchPage(int pageNum, int pageSize, String keyword);

    /**
     * 获取当前进行中的批次
     */
    List<Batch> getCurrentBatches();

    /**
     * 延长申请截止时间
     */
    void extendApplyEndTime(Long batchId, java.time.LocalDateTime newEndTime);

    /**
     * 延长登记截止时间
     */
    void extendRegisterEndTime(Long batchId, java.time.LocalDateTime newEndTime);
}