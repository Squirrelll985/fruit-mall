package com.fruitmall.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/** 商家新增/编辑商品时提交的表单 */
@Data
public class ProductForm {

    private Long id;

    @NotNull(message = "请选择分类")
    private Long categoryId;

    @NotBlank(message = "商品名称不能为空")
    private String name;

    private String subtitle;

    @NotNull(message = "请填写售价")
    @DecimalMin(value = "0.01", message = "售价必须大于 0")
    private BigDecimal price;

    private BigDecimal originalPrice;

    private String unit;

    @NotNull(message = "请填写库存")
    @Min(value = 0, message = "库存不能为负数")
    private Integer stock;

    private String origin;
    private String description;
    private String coverImage;
}
