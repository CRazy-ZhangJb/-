package com.coldclothes.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 衣服款式实体类
 */
@Data
@TableName("clothes_style")
@ApiModel(value = "ClothesStyle", description = "衣服款式实体")
public class ClothesStyle implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "款式名称")
    private String styleName;

    @ApiModelProperty(value = "款式编码")
    private String styleCode;

    @ApiModelProperty(value = "适用性别: 1-男, 2-女, 3-通用")
    private Integer gender;

    @ApiModelProperty(value = "款式图片URL")
    private String imageUrl;

    @ApiModelProperty(value = "尺码推荐表URL")
    private String sizeChartUrl;

    @ApiModelProperty(value = "款式描述")
    private String description;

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