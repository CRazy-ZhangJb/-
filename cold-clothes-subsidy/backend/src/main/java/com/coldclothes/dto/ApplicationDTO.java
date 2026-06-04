package com.coldclothes.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 申请DTO
 */
@Data
@ApiModel(value = "ApplicationDTO", description = "申请请求参数")
public class ApplicationDTO {

    @NotNull(message = "批次ID不能为空")
    @ApiModelProperty(value = "批次ID", required = true)
    private Long batchId;

    @ApiModelProperty(value = "申请理由")
    private String reason;
}