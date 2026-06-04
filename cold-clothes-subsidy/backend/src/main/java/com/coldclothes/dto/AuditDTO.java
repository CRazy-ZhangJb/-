package com.coldclothes.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 审核DTO
 */
@Data
@ApiModel(value = "AuditDTO", description = "审核请求参数")
public class AuditDTO {

    @NotEmpty(message = "申请ID列表不能为空")
    @ApiModelProperty(value = "申请ID列表", required = true)
    private List<Long> applicationIds;

    @NotNull(message = "审核状态不能为空")
    @ApiModelProperty(value = "审核状态: 1-通过, 2-不通过", required = true)
    private Integer status;

    @ApiModelProperty(value = "审核备注/不通过理由")
    private String remark;
}