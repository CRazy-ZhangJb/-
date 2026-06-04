package com.coldclothes.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 学生登录DTO
 */
@Data
@ApiModel(value = "StudentLoginDTO", description = "学生登录请求参数")
public class StudentLoginDTO {

    @NotBlank(message = "学号不能为空")
    @ApiModelProperty(value = "学号", required = true)
    private String studentNo;

    @NotBlank(message = "密码不能为空")
    @ApiModelProperty(value = "身份证后六位", required = true)
    private String password;
}