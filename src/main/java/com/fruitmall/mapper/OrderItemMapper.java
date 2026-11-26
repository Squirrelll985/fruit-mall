package com.fruitmall.mapper;

import com.fruitmall.entity.OrderItem;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderItemMapper {

    @Insert("""
            <script>
            INSERT INTO t_order_item(order_id, product_id, product_name, product_image, price, quantity, subtotal)
            VALUES
            <foreach collection="list" item="it" separator=",">
                (#{it.orderId}, #{it.productId}, #{it.productName}, #{it.productImage}, #{it.price}, #{it.quantity}, #{it.subtotal})
            </foreach>
            </script>
            """)
    int batchInsert(@Param("list") List<OrderItem> items);

    @Select("SELECT * FROM t_order_item WHERE order_id = #{orderId} ORDER BY id ASC")
    List<OrderItem> listByOrderId(Long orderId);
}
