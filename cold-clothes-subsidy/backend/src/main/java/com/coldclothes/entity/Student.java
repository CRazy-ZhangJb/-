package com.coldclothes.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 学生实体类
 */
@Data
@TableName("student")
@ApiModel(value = "Student", description = "学生实体")
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "学号")
    private String studentNo;

    @ApiModelProperty(value = "身份证后六位")
    private String idCardLastSix;

    @ApiModelProperty(value = "姓名")
    private String name;

    @ApiModelProperty(value = "性别: 1-男, 2-女")
    private Integer gender;

    @ApiModelProperty(value = "学院ID")
    private Long collegeId;

    @ApiModelProperty(value = "学院名称")
    private String collegeName;

    @ApiModelProperty(value = "年级")
    private String grade;

    @ApiModelProperty(value = "班级")
    private String className;

    @ApiModelProperty(value = "联系电话")
    private String phone;

    @ApiModelProperty(value = "困难等级")
    private String difficultyLevel;

    @ApiModelProperty(value = "微信OpenID")
    private String wxOpenid;

    @ApiModelProperty(value = "状态: 0-禁用, 1-启用")
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;

    @TableLogic
    @ApiModelProperty(value = "逻辑删除")
    private Integer deleted;
}