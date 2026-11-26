package com.fruitmall.entity;

import lombok.Data;

import java.time.LocalDateTime;

/** 店铺。一个商家账号对应一家店，商品挂在店铺下 */
@Data
public class Shop {

    private Long id;
    private Long merchantId;
    private String shopName;
    private String logo;
    private String intro;
    private Integer status;
    private LocalDateTime createTime;

    /** 关联查询带出的商家账号与商品数 */
    private String merchantName;
    private Integer productCount;
}
