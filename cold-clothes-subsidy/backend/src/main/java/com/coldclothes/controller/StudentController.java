package com.coldclothes.controller;

import com.coldclothes.entity.Student;
import com.coldclothes.mapper.StudentMapper;
import com.coldclothes.utils.JwtUtil;
import com.coldclothes.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "学生管理")
@RestController
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentMapper studentMapper;
    private final JwtUtil jwtUtil;

    @ApiOperation("解绑微信")
    @PutMapping("/unbind-wx")
    public Result<String> unbindWechat(@RequestHeader("Authorization") String token) {
        Long studentId = jwtUtil.getUserId(token.replace("Bearer ", ""));
        Student student = studentMapper.selectById(studentId);
        if (student == null) return Result.error("学生不存在");
        student.setWxOpenid(null);
        studentMapper.updateById(student);
        return Result.success("微信解绑成功");
    }

    @ApiOperation("管理员解绑指定学生微信")
    @PutMapping("/unbind-wx/{studentId}")
    public Result<String> adminUnbindWechat(@PathVariable Long studentId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) return Result.error("学生不存在");
        student.setWxOpenid(null);
        studentMapper.updateById(student);
        return Result.success("微信解绑成功");
    }
}
