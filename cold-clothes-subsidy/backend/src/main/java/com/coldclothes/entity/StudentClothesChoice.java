package com.coldclothes.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 学生衣服选择实体类
 */
@Data
@TableName("student_clothes_choice")
@ApiModel(value = "StudentClothesChoice", description = "学生衣服选择实体")
public class StudentClothesChoice implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "申请ID")
    private Long applicationId;

    @ApiModelProperty(value = "批次ID")
    private Long batchId;

    @ApiModelProperty(value = "学生ID")
    private Long studentId;

    @ApiModelProperty(value = "学号")
    private String studentNo;

    @ApiModelProperty(value = "学生姓名")
    private String studentName;

    @ApiModelProperty(value = "性别: 1-男, 2-女")
    private Integer gender;

    @ApiModelProperty(value = "学院ID")
    private Long collegeId;

    @ApiModelProperty(value = "学院名称")
    private String collegeName;

    @ApiModelProperty(value = "款式ID")
    private Long styleId;

    @ApiModelProperty(value = "款式名称")
    private String styleName;

    @ApiModelProperty(value = "款式编码")
    private String styleCode;

    @ApiModelProperty(value = "尺码ID")
    private Long sizeId;

    @ApiModelProperty(value = "尺码名称")
    private String sizeName;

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