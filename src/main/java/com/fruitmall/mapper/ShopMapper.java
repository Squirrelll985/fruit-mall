package com.fruitmall.mapper;

import com.fruitmall.entity.Shop;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ShopMapper {

    @Select("SELECT * FROM t_shop WHERE merchant_id = #{merchantId} LIMIT 1")
    Shop findByMerchantId(Long merchantId);

    @Select("SELECT * FROM t_shop WHERE id = #{id}")
    Shop findById(Long id);

    @Select("SELECT * FROM t_shop WHERE status = 1 ORDER BY id ASC")
    List<Shop> listEnabled();

    @Insert("INSERT INTO t_shop(merchant_id, shop_name, logo, intro, status, create_time) " +
            "VALUES(#{merchantId}, #{shopName}, #{logo}, #{intro}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Shop shop);
}
