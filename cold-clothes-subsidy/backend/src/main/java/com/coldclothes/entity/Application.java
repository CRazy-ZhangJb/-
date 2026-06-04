package com.coldclothes.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 申请实体类
 */
@Data
@TableName("application")
@ApiModel(value = "Application", description = "申请实体")
public class Application implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "批次ID")
    private Long batchId;

    @ApiModelProperty(value = "学生ID")
    private Long studentId;

    @ApiModelProperty(value = "学号")
    private String studentNo;

    @ApiModelProperty(value = "学生姓名")
    private String studentName;

    @ApiModelProperty(value = "学院ID")
    private Long collegeId;

    @ApiModelProperty(value = "学院名称")
    private String collegeName;

    @ApiModelProperty(value = "年级")
    private String grade;

    @ApiModelProperty(value = "班级")
    private String className;

    @ApiModelProperty(value = "性别: 1-男, 2-女")
    private Integer gender;

    @ApiModelProperty(value = "困难等级")
    private String difficultyLevel;

    @ApiModelProperty(value = "申请理由")
    private String reason;

    @ApiModelProperty(value = "辅导员审核状态: 0-待审核, 1-通过, 2-不通过")
    private Integer counselorStatus;

    @ApiModelProperty(value = "辅导员ID")
    private Long counselorId;

    @ApiModelProperty(value = "辅导员备注")
    private String counselorRemark;

    @ApiModelProperty(value = "辅导员审核时间")
    private LocalDateTime counselorTime;

    @ApiModelProperty(value = "学院审核状态: 0-待审核, 1-通过, 2-不通过")
    private Integer collegeStatus;

    @ApiModelProperty(value = "学院审核人ID")
    private Long collegeIdAudit;

    @ApiModelProperty(value = "学院备注")
    private String collegeRemark;

    @ApiModelProperty(value = "学院审核时间")
    private LocalDateTime collegeTime;

    @ApiModelProperty(value = "学校审核状态: 0-待审核, 1-通过, 2-不通过")
    private Integer schoolStatus;

    @ApiModelProperty(value = "学校审核人ID")
    private Long schoolId;

    @ApiModelProperty(value = "学校备注")
    private String schoolRemark;

    @ApiModelProperty(value = "学校审核时间")
    private LocalDateTime schoolTime;

    @ApiModelProperty(value = "最终状态: 0-审核中, 1-通过, 2-不通过")
    private Integer finalStatus;

    @ApiModelProperty(value = "是否已通知")
    private Integer isNotified;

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