package com.coldclothes.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 尺码实体类
 */
@Data
@TableName("clothes_size")
@ApiModel(value = "ClothesSize", description = "尺码实体")
public class ClothesSize implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "款式ID")
    private Long styleId;

    @ApiModelProperty(value = "尺码名称: S,M,L,XL,XXL,XXXL")
    private String sizeName;

    @ApiModelProperty(value = "尺码编码")
    private String sizeCode;

    @ApiModelProperty(value = "排序")
    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @TableLogic
    @ApiModelProperty(value = "逻辑删除")
    private Integer deleted;
}