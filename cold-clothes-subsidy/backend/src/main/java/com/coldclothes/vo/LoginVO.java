package com.coldclothes.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 登录返回VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "LoginVO", description = "登录返回结果")
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "Token")
    private String token;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "用户名")
    private String username;

    @ApiModelProperty(value = "真实姓名")
    private String realName;

    @ApiModelProperty(value = "用户类型: 1-管理员, 2-辅导员, 3-学院用户, 4-学校用户, 5-学生")
    private Integer userType;

    @ApiModelProperty(value = "性别: 1-男, 2-女")
    private Integer gender;

    @ApiModelProperty(value = "所属学院ID")
    private Long collegeId;
}