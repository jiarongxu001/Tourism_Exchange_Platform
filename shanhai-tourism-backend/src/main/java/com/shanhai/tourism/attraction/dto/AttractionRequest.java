package com.shanhai.tourism.attraction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 景点新增/编辑请求DTO
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@Schema(description = "景点新增/编辑请求")
public class AttractionRequest {

    @Schema(description = "景点ID（编辑时必填）")
    private Long id;

    @Schema(description = "景点名称", required = true)
    @NotBlank(message = "景点名称不能为空")
    @Size(max = 100, message = "景点名称不能超过100个字符")
    private String name;

    @Schema(description = "景点描述", required = true)
    @NotBlank(message = "景点描述不能为空")
    private String description;

    @Schema(description = "省份", required = true)
    @NotBlank(message = "省份不能为空")
    private String province;

    @Schema(description = "城市", required = true)
    @NotBlank(message = "城市不能为空")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "景点分类", required = true)
    @NotBlank(message = "景点分类不能为空")
    private String category;

    @Schema(description = "景点等级")
    private String level;

    @Schema(description = "门票价格")
    @DecimalMin(value = "0", message = "门票价格不能为负数")
    private BigDecimal ticketPrice;

    @Schema(description = "开放时间")
    private String openingHours;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "景点图片（JSON数组字符串）")
    private String images;

    @Schema(description = "标签（逗号分隔）")
    private String tags;
}
