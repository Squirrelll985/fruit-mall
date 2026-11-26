package com.fruitmall.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CartItem {

    private Long id;
    private Long userId;
    private Long productId;
    private Integer quantity;
    private LocalDateTime createTime;

    /** 关联商品信息，购物车列表页直接展示 */
    private String productName;
    private String coverImage;
    private BigDecimal price;
    private String unit;
    private Integer stock;
    private Integer shelfStatus;
    private Long shopId;
    private String shopName;

    public BigDecimal getSubtotal() {
        if (price == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
