package com.fruitmall.mapper;

import com.fruitmall.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {

    int insert(Order order);

    Order findById(Long id);

    List<Order> pageByUser(@Param("userId") Long userId,
                           @Param("status") String status,
                           @Param("offset") int offset,
                           @Param("limit") int limit);

    long countByUser(@Param("userId") Long userId, @Param("status") String status);

    List<Order> pageByShop(@Param("shopId") Long shopId,
                           @Param("status") String status,
                           @Param("offset") int offset,
                           @Param("limit") int limit);

    long countByShop(@Param("shopId") Long shopId, @Param("status") String status);

    List<Order> pageAll(@Param("status") String status,
                        @Param("keyword") String keyword,
                        @Param("offset") int offset,
                        @Param("limit") int limit);

    long countAll(@Param("status") String status, @Param("keyword") String keyword);

    int updateStatus(@Param("id") Long id,
                     @Param("fromStatus") String fromStatus,
                     @Param("toStatus") String toStatus,
                     @Param("payTime") LocalDateTime payTime,
                     @Param("shipTime") LocalDateTime shipTime);

    long countByStatus(@Param("status") String status, @Param("shopId") Long shopId);

    BigDecimal sumPayAmount(@Param("shopId") Long shopId);

    List<Map<String, Object>> trend7Days(@Param("shopId") Long shopId);

    List<Map<String, Object>> salesByCategory(@Param("shopId") Long shopId);
}
