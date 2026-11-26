package com.fruitmall.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 结算页按店铺聚合后的结构。购物车可能来自多家店铺，
 * 每个店铺单独成单，运费也按店铺分别计算。
 */
@Data
public class ShopOrderGroup {

    private Long shopId;
    private String shopName;
    private List<com.fruitmall.entity.CartItem> items = new ArrayList<>();
    private BigDecimal goodsAmount = BigDecimal.ZERO;
    private BigDecimal freight = BigDecimal.ZERO;

    public BigDecimal getPayAmount() {
        return goodsAmount.add(freight);
    }
}
