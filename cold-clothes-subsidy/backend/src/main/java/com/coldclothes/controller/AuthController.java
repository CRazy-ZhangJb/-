package com.coldclothes.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.coldclothes.dto.LoginDTO;
import com.coldclothes.dto.StudentLoginDTO;
import com.coldclothes.entity.Student;
import com.coldclothes.entity.SysUser;
import com.coldclothes.mapper.StudentMapper;
import com.coldclothes.mapper.SysUserMapper;
import com.coldclothes.mapper.WhitelistMapper;
import com.coldclothes.utils.JwtUtil;
import com.coldclothes.vo.LoginVO;
import com.coldclothes.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器
 */
@Api(tags = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserMapper userMapper;
    private final StudentMapper studentMapper;
    private final WhitelistMapper whitelistMapper;
    private final JwtUtil jwtUtil;

    @ApiOperation("管理员登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, dto.getUsername());
        SysUser user = userMapper.selectOne(wrapper);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 实际项目中应使用BCrypt验证密码
        // if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
        //     return Result.error("密码错误");
        // }
        if (!"123456".equals(dto.getPassword())) {
            return Result.error("密码错误");
        }
        
        // 验证白名单(用户9447为超级管理员,自动授权)
        if (user.getId() != 9447L) {
            LambdaQueryWrapper<com.coldclothes.entity.Whitelist> whitelistWrapper = new LambdaQueryWrapper<>();
            whitelistWrapper.eq(com.coldclothes.entity.Whitelist::getUserId, user.getId());
            if (!whitelistMapper.exists(whitelistWrapper)) {
                return Result.error("您没有权限访问该系统，请联系管理员(9447)授权");
            }
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());
        LoginVO loginVO = LoginVO.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .userType(user.getUserType())
                .build();
        
        return Result.success("登录成功", loginVO);
    }

    @ApiOperation("学生登录")
    @PostMapping("/student/login")
    public Result<LoginVO> studentLogin(@Valid @RequestBody StudentLoginDTO dto) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getStudentNo, dto.getStudentNo());
        Student student = studentMapper.selectOne(wrapper);
        
        if (student == null) {
            return Result.error("学号不存在");
        }
        
        // 验证密码(身份证后六位)
        if (!student.getIdCardLastSix().equals(dto.getPassword())) {
            return Result.error("密码错误");
        }
        
        // 验证是否为困难认定学生
        if (student.getDifficultyLevel() == null || student.getDifficultyLevel().isEmpty()) {
            return Result.error("您不符合申请条件，仅困难认定学生可申请");
        }
        
        String token = jwtUtil.generateToken(student.getId(), student.getStudentNo(), 5);
        LoginVO loginVO = LoginVO.builder()
                .token(token)
                .userId(student.getId())
                .username(student.getStudentNo())
                .realName(student.getName())
                .userType(5)
                .gender(student.getGender())
                .collegeId(student.getCollegeId())
                .build();

        return Result.success("登录成功", loginVO);
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/info")
    public Result<Object> getUserInfo(@RequestHeader("Authorization") String token) {
        try {
            String actualToken = token.replace("Bearer ", "");
            Long userId = jwtUtil.getUserId(actualToken);
            Integer userType = jwtUtil.getUserType(actualToken);
            
            if (userType == 5) {
                // 学生
                Student student = studentMapper.selectById(userId);
                return Result.success(student);
            } else {
                // 管理员
                SysUser user = userMapper.selectById(userId);
                return Result.success(user);
            }
        } catch (Exception e) {
            return Result.error("Token无效或已过期");
        }
    }
}