package com.coldclothes.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coldclothes.dto.ApplicationDTO;
import com.coldclothes.dto.AuditDTO;
import com.coldclothes.entity.Application;
import com.coldclothes.service.ApplicationService;
import com.coldclothes.utils.JwtUtil;
import com.coldclothes.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "申请管理")
@RestController
@RequestMapping("/application")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final JwtUtil jwtUtil;

    @ApiOperation("学生申请")
    @PostMapping("/apply")
    public Result<String> apply(@Valid @RequestBody ApplicationDTO dto,
                               @RequestHeader("Authorization") String token) {
        Long studentId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        applicationService.apply(dto, studentId);
        return Result.success("申请成功");
    }

    @ApiOperation("获取申请详情")
    @GetMapping("/{id}")
    public Result<Application> getDetail(@PathVariable Long id) {
        return Result.success(applicationService.getApplicationDetail(id));
    }

    @ApiOperation("分页查询申请列表")
    @GetMapping("/page")
    public Result<Page<Application>> getPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(applicationService.getApplicationPage(
                pageNum, pageSize, batchId, collegeId, status, keyword));
    }

    @ApiOperation("辅导员审核")
    @PostMapping("/audit/counselor")
    public Result<String> counselorAudit(@Valid @RequestBody AuditDTO dto,
                                        @RequestHeader("Authorization") String token) {
        Long counselorId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        applicationService.counselorAudit(dto, counselorId);
        return Result.success("审核成功");
    }

    @ApiOperation("学院审核")
    @PostMapping("/audit/college")
    public Result<String> collegeAudit(@Valid @RequestBody AuditDTO dto,
                                      @RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        applicationService.collegeAudit(dto, userId);
        return Result.success("审核成功");
    }

    @ApiOperation("学校审核")
    @PostMapping("/audit/school")
    public Result<String> schoolAudit(@Valid @RequestBody AuditDTO dto,
                                     @RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        applicationService.schoolAudit(dto, userId);
        return Result.success("审核成功");
    }

    @ApiOperation("辅导员提交到学院")
    @PostMapping("/submit-to-college")
    public Result<String> submitToCollege(@RequestParam Long batchId,
                                         @RequestParam Long collegeId,
                                         @RequestHeader("Authorization") String token) {
        Long counselorId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        applicationService.submitToCollege(batchId, collegeId, counselorId);
        return Result.success("提交成功");
    }

    @ApiOperation("获取学生申请列表")
    @GetMapping("/student/list")
    public Result<Page<Application>> getStudentApplications(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestHeader("Authorization") String token) {
        Long studentId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        return Result.success(applicationService.getStudentApplications(studentId, pageNum, pageSize));
    }

    @ApiOperation("获取统计信息")
    @GetMapping("/statistics/{batchId}")
    public Result<Object> getStatistics(@PathVariable Long batchId) {
        return Result.success(applicationService.getStatistics(batchId));
    }

    @ApiOperation("导出申请明细表(Excel)")
    @GetMapping("/export/{batchId}")
    public void exportApplications(@PathVariable Long batchId, HttpServletResponse response) {
        applicationService.exportApplications(batchId, response);
    }

    @ApiOperation("导出审核汇总表(Excel)")
    @GetMapping("/export/summary/{batchId}")
    public void exportSummary(@PathVariable Long batchId, HttpServletResponse response) {
        applicationService.exportSummary(batchId, response);
    }

    @ApiOperation("获取学生通知状态")
    @GetMapping("/notification/status")
    public Result<Map<String, Object>> getNotificationStatus(@RequestHeader("Authorization") String token) {
        Long studentId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        Map<String, Object> result = new HashMap<>();
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Application> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(Application::getStudentId, studentId)
               .eq(Application::getDeleted, 0)
               .eq(Application::getIsNotified, 1);
        result.put("notifiedPass", applicationService.getApplicationDetail(0L)); // stub
        return Result.success(result);
    }
}
