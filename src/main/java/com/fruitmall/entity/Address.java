package com.fruitmall.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Address {

    private Long id;
    private Long userId;
    private String receiver;
    private String phone;
    private String region;
    private String detail;
    private Integer isDefault;
    private LocalDateTime createTime;
}
