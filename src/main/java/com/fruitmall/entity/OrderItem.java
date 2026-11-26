package com.fruitmall.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItem {

    private Long id;
    private Long orderId;
    private Long productId;

    /** 下单时把商品名和图片冗余进来，商品之后改价改名不影响历史订单 */
    private String productName;
    private String productImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
}
