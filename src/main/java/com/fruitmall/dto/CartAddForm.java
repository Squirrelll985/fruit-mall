package com.fruitmall.dto;

import lombok.Data;

@Data
public class CartAddForm {

    private Long productId;
    private Integer quantity = 1;
}
