package com.fruitmall.mapper;

import com.fruitmall.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品查询条件组合比较多，统一写在 ProductMapper.xml 里，
 * 接口这边只保留方法签名和参数名。
 */
@Mapper
public interface ProductMapper {

    List<Product> search(@Param("keyword") String keyword,
                         @Param("categoryId") Long categoryId,
                         @Param("shopId") Long shopId,
                         @Param("shelfStatus") Integer shelfStatus,
                         @Param("sort") String sort,
                         @Param("offset") int offset,
                         @Param("limit") int limit);

    long countSearch(@Param("keyword") String keyword,
                     @Param("categoryId") Long categoryId,
                     @Param("shopId") Long shopId,
                     @Param("shelfStatus") Integer shelfStatus);

    Product findById(Long id);

    int insert(Product product);

    int update(Product product);

    int updateShelf(@Param("id") Long id, @Param("shopId") Long shopId, @Param("shelfStatus") Integer shelfStatus);

    /**
     * 扣库存时把 stock >= quantity 写进 where，靠数据库的行锁兜住并发，
     * 返回 0 说明库存不够，Service 抛异常回滚整个下单事务。
     */
    int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    /** 取消订单时把库存和销量还回去 */
    int increaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    int countByShop(@Param("shopId") Long shopId, @Param("shelfStatus") Integer shelfStatus);

    long countAll();

    List<Product> topSales(@Param("limit") int limit);

    List<Product> lowStock(@Param("shopId") Long shopId, @Param("threshold") int threshold, @Param("limit") int limit);
}
