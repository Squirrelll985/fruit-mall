package com.fruitmall.entity;

import lombok.Data;

import java.time.LocalDateTime;

/** 商品分类，首页左侧导航和商家发布商品时下拉框都读这张表 */
@Data
public class Category {

    private Long id;
    private String name;
    private Integer sortNo;
    private String icon;
    private Integer status;
    private LocalDateTime createTime;

    /** 该分类下在售商品数，分类管理页统计用 */
    private Integer productCount;
}
