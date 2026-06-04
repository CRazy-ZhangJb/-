package com.coldclothes.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 衣服选择DTO
 */
@Data
@ApiModel(value = "ClothesChoiceDTO", description = "衣服选择请求参数")
public class ClothesChoiceDTO {

    @NotNull(message = "批次ID不能为空")
    @ApiModelProperty(value = "批次ID", required = true)
    private Long batchId;

    @NotNull(message = "款式ID不能为空")
    @ApiModelProperty(value = "款式ID", required = true)
    private Long styleId;

    @NotNull(message = "尺码ID不能为空")
    @ApiModelProperty(value = "尺码ID", required = true)
    private Long sizeId;
}