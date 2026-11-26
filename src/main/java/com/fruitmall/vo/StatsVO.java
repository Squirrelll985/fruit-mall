package com.fruitmall.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** 管理员看板的数据集合 */
@Data
public class StatsVO {

    private long userCount;
    private long productCount;
    private long orderCount;
    private long pendingPay;
    private long pendingShip;
    private long todayOrders;
    private BigDecimal salesAmount = BigDecimal.ZERO;
    private List<Map<String, Object>> trend;
    private List<Map<String, Object>> categoryShare;
}
