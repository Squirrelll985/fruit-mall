package com.fruitmall.service;

import com.fruitmall.common.BizException;
import com.fruitmall.entity.Shop;
import com.fruitmall.mapper.ShopMapper;
import org.springframework.stereotype.Service;

@Service
public class ShopService {

    private final ShopMapper shopMapper;

    public ShopService(ShopMapper shopMapper) {
        this.shopMapper = shopMapper;
    }

    public Shop getByMerchant(Long merchantId) {
        Shop shop = shopMapper.findByMerchantId(merchantId);
        if (shop == null) {
            throw new BizException(404, "当前商家账号还没有绑定店铺");
        }
        return shop;
    }

    public Shop getById(Long id) {
        return shopMapper.findById(id);
    }
}
