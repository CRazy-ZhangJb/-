package com.coldclothes.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coldclothes.dto.BatchDTO;
import com.coldclothes.entity.Batch;
import com.coldclothes.service.BatchService;
import com.coldclothes.utils.JwtUtil;
import com.coldclothes.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@Api(tags = "批次管理")
@RestController
@RequestMapping("/batch")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;
    private final JwtUtil jwtUtil;

    @ApiOperation("创建批次")
    @PostMapping
    public Result<Long> createBatch(@Valid @RequestBody BatchDTO dto,
                                     @RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        Long batchId = batchService.createBatch(dto, userId);
        return Result.success("创建成功", batchId);
    }

    @ApiOperation("修改批次")
    @PutMapping
    public Result<Void> updateBatch(@Valid @RequestBody BatchDTO dto) {
        batchService.updateBatch(dto);
        return Result.success();
    }

    @ApiOperation("删除批次")
    @DeleteMapping("/{id}")
    public Result<Void> deleteBatch(@PathVariable Long id) {
        batchService.deleteBatch(id);
        return Result.success();
    }

    @ApiOperation("获取批次详情")
    @GetMapping("/{id}")
    public Result<Batch> getBatchDetail(@PathVariable Long id) {
        return Result.success(batchService.getBatchDetail(id));
    }

    @ApiOperation("分页查询批次列表")
    @GetMapping("/page")
    public Result<Page<Batch>> getBatchPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(batchService.getBatchPage(pageNum, pageSize, keyword));
    }

    @ApiOperation("获取当前进行中的批次")
    @GetMapping("/current")
    public Result<List<Batch>> getCurrentBatches() {
        return Result.success(batchService.getCurrentBatches());
    }

    @ApiOperation("延长申请截止时间")
    @PutMapping("/{id}/extend-apply")
    public Result<Void> extendApplyEndTime(@PathVariable Long id,
                                            @RequestParam LocalDateTime newEndTime) {
        batchService.extendApplyEndTime(id, newEndTime);
        return Result.success();
    }

    @ApiOperation("延长登记截止时间")
    @PutMapping("/{id}/extend-register")
    public Result<Void> extendRegisterEndTime(@PathVariable Long id,
                                               @RequestParam LocalDateTime newEndTime) {
        batchService.extendRegisterEndTime(id, newEndTime);
        return Result.success();
    }
}