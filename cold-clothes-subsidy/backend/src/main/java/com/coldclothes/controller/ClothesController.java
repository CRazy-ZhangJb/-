package com.coldclothes.controller;

import com.coldclothes.entity.ClothesSize;
import com.coldclothes.entity.ClothesStyle;
import com.coldclothes.entity.StudentClothesChoice;
import com.coldclothes.service.ClothesService;
import com.coldclothes.utils.JwtUtil;
import com.coldclothes.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Api(tags = "衣服管理")
@RestController
@RequestMapping("/clothes")
@RequiredArgsConstructor
public class ClothesController {

    private final ClothesService clothesService;
    private final JwtUtil jwtUtil;

    @ApiOperation("添加款式")
    @PostMapping("/style")
    public Result<Void> addStyle(@RequestBody ClothesStyle style) {
        clothesService.addStyle(style);
        return Result.success();
    }

    @ApiOperation("修改款式")
    @PutMapping("/style")
    public Result<Void> updateStyle(@RequestBody ClothesStyle style) {
        clothesService.updateStyle(style);
        return Result.success();
    }

    @ApiOperation("删除款式")
    @DeleteMapping("/style/{id}")
    public Result<Void> deleteStyle(@PathVariable Long id) {
        clothesService.deleteStyle(id);
        return Result.success();
    }

    @ApiOperation("获取款式列表")
    @GetMapping("/style/list")
    public Result<List<ClothesStyle>> getStyleList(
            @RequestParam(required = false) Integer gender) {
        return Result.success(clothesService.getStyleList(gender));
    }

    @ApiOperation("获取款式详情")
    @GetMapping("/style/{id}")
    public Result<Map<String, Object>> getStyleDetail(@PathVariable Long id) {
        return Result.success(clothesService.getStyleDetail(id));
    }

    @ApiOperation("上传款式图片")
    @PostMapping("/style/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        return Result.success(clothesService.uploadStyleImage(file));
    }

    @ApiOperation("上传尺码推荐表")
    @PostMapping("/style/upload-chart")
    public Result<String> uploadSizeChart(@RequestParam("file") MultipartFile file) {
        return Result.success(clothesService.uploadStyleImage(file));
    }

    @ApiOperation("添加尺码")
    @PostMapping("/size")
    public Result<Void> addSize(@RequestBody ClothesSize size) {
        clothesService.addSize(size);
        return Result.success();
    }

    @ApiOperation("删除尺码")
    @DeleteMapping("/size/{id}")
    public Result<Void> deleteSize(@PathVariable Long id) {
        clothesService.deleteSize(id);
        return Result.success();
    }

    @ApiOperation("获取尺码列表")
    @GetMapping("/size/list/{styleId}")
    public Result<List<ClothesSize>> getSizeList(@PathVariable Long styleId) {
        return Result.success(clothesService.getSizeList(styleId));
    }

    @ApiOperation("学生选择衣服")
    @PostMapping("/choose")
    public Result<String> chooseClothes(@RequestParam Long applicationId,
                                       @RequestParam Long styleId,
                                       @RequestParam Long sizeId,
                                       @RequestHeader("Authorization") String token) {
        Long studentId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        clothesService.chooseClothes(applicationId, styleId, sizeId, studentId);
        return Result.success("选择成功");
    }

    @ApiOperation("学生修改选择")
    @PutMapping("/choose")
    public Result<String> updateChoice(@RequestParam Long applicationId,
                                      @RequestParam Long styleId,
                                      @RequestParam Long sizeId,
                                      @RequestHeader("Authorization") String token) {
        Long studentId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        clothesService.updateChoice(applicationId, styleId, sizeId, studentId);
        return Result.success("修改成功");
    }

    @ApiOperation("管理员修改学生选择")
    @PutMapping("/choose/admin/{choiceId}")
    public Result<String> adminUpdateChoice(@PathVariable Long choiceId,
                                           @RequestParam Long styleId,
                                           @RequestParam Long sizeId) {
        clothesService.adminUpdateChoice(choiceId, styleId, sizeId);
        return Result.success("修改成功");
    }

    @ApiOperation("获取学生选择详情")
    @GetMapping("/choose/{applicationId}")
    public Result<StudentClothesChoice> getStudentChoice(@PathVariable Long applicationId) {
        return Result.success(clothesService.getStudentChoice(applicationId));
    }

    @ApiOperation("统计报表")
    @GetMapping("/statistics/{batchId}")
    public Result<List<Map<String, Object>>> getStatistics(@PathVariable Long batchId) {
        return Result.success(clothesService.getStatistics(batchId));
    }

    @ApiOperation("学院统计报表")
    @GetMapping("/statistics/college/{batchId}")
    public Result<List<Map<String, Object>>> getCollegeStatistics(@PathVariable Long batchId) {
        return Result.success(clothesService.getCollegeStatistics(batchId));
    }
}