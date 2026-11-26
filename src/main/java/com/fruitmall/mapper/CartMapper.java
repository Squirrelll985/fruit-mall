package com.fruitmall.mapper;

import com.fruitmall.entity.CartItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CartMapper {

    /**
     * 购物车列表直接连商品和店铺，省得在 Service 里再查一遍，
     * 数量只有几十条，join 的代价可以忽略。
     */
    @Select("""
            SELECT ci.id, ci.user_id, ci.product_id, ci.quantity, ci.create_time,
                   p.name AS product_name, p.cover_image, p.price, p.unit, p.stock, p.shelf_status,
                   p.shop_id, s.shop_name
            FROM t_cart_item ci
            JOIN t_product p ON p.id = ci.product_id
            JOIN t_shop s ON s.id = p.shop_id
            WHERE ci.user_id = #{userId}
            ORDER BY s.id ASC, ci.id DESC
            """)
    List<CartItem> listByUser(Long userId);

    @Select("SELECT * FROM t_cart_item WHERE user_id = #{userId} AND product_id = #{productId}")
    CartItem findByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    @Insert("INSERT INTO t_cart_item(user_id, product_id, quantity, create_time) " +
            "VALUES(#{userId}, #{productId}, #{quantity}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CartItem item);

    @Update("UPDATE t_cart_item SET quantity = #{quantity} WHERE id = #{id} AND user_id = #{userId}")
    int updateQuantity(@Param("id") Long id, @Param("userId") Long userId, @Param("quantity") Integer quantity);

    @Delete("DELETE FROM t_cart_item WHERE id = #{id} AND user_id = #{userId}")
    int deleteById(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("DELETE FROM t_cart_item WHERE user_id = #{userId} AND product_id = #{productId}")
    int deleteByProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    @Select("SELECT IFNULL(SUM(quantity), 0) FROM t_cart_item WHERE user_id = #{userId}")
    int countByUser(Long userId);
}
