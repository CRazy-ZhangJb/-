package com.coldclothes.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 批次实体类
 */
@Data
@TableName("batch")
@ApiModel(value = "Batch", description = "批次实体")
public class Batch implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "批次名称")
    private String batchName;

    @ApiModelProperty(value = "学年, 如: 2024-2025")
    private String academicYear;

    @ApiModelProperty(value = "困难等级: special-特别困难, comparative-比较困难, general-一般困难")
    private String difficultyLevel;

    @ApiModelProperty(value = "申请开始时间")
    private LocalDateTime applyStartTime;

    @ApiModelProperty(value = "申请截止时间")
    private LocalDateTime applyEndTime;

    @ApiModelProperty(value = "登记截止时间")
    private LocalDateTime registerEndTime;

    @ApiModelProperty(value = "状态: 0-未开始, 1-进行中, 2-已结束")
    private Integer status;

    @ApiModelProperty(value = "创建人ID")
    private Long createBy;

    @ApiModelProperty(value = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @ApiModelProperty(value = "逻辑删除")
    private Integer deleted;
}