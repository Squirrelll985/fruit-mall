package com.fruitmall.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Product {

    private Long id;
    private Long shopId;
    private Long categoryId;
    private String name;
    private String subtitle;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String unit;
    private Integer stock;
    private Integer sales;
    private String origin;
    private String description;
    private String coverImage;

    /** 1 上架，0 下架 */
    private Integer shelfStatus;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 关联查询带出的字段 */
    private String shopName;
    private String categoryName;
}
