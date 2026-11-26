package com.fruitmall.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;

/** 结算页提交的表单，一次提交可能生成多张订单（按店铺拆单） */
@Data
public class OrderSubmitForm {

    @NotBlank(message = "收货人不能为空")
    private String receiverName;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String receiverPhone;

    @NotBlank(message = "收货地址不能为空")
    private String receiverAddress;

    private String remark;

    /** 为空表示结算购物车中全部商品 */
    private List<Long> itemIds;
}
