package com.fruitmall.dto;

import lombok.Data;

@Data
public class CategoryForm {

    private Long id;
    private String name;
    private Integer sortNo = 99;
    private String icon;
    private Integer status = 1;
}
