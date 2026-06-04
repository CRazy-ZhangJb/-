package com.coldclothes.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 批次DTO
 */
@Data
@ApiModel(value = "BatchDTO", description = "批次创建/修改请求参数")
public class BatchDTO {

    @ApiModelProperty(value = "批次ID(修改时必填)")
    private Long id;

    @NotBlank(message = "批次名称不能为空")
    @ApiModelProperty(value = "批次名称", required = true)
    private String batchName;

    @NotBlank(message = "学年不能为空")
    @ApiModelProperty(value = "学年", required = true)
    private String academicYear;

    @NotBlank(message = "困难等级不能为空")
    @ApiModelProperty(value = "困难等级: special-特别困难, comparative-比较困难, general-一般困难", required = true)
    private String difficultyLevel;

    @NotNull(message = "申请开始时间不能为空")
    @ApiModelProperty(value = "申请开始时间", required = true)
    private LocalDateTime applyStartTime;

    @NotNull(message = "申请截止时间不能为空")
    @ApiModelProperty(value = "申请截止时间", required = true)
    private LocalDateTime applyEndTime;

    @ApiModelProperty(value = "登记截止时间")
    private LocalDateTime registerEndTime;
}