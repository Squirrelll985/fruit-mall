package com.fruitmall.service;

import com.fruitmall.common.BizException;
import com.fruitmall.entity.CartItem;
import com.fruitmall.entity.Product;
import com.fruitmall.mapper.CartMapper;
import com.fruitmall.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    /** 单个商品一次最多加 99 件，超过没有实际意义 */
    private static final int MAX_QUANTITY = 99;

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;

    public CartService(CartMapper cartMapper, ProductMapper productMapper) {
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
    }

    public List<CartItem> list(Long userId) {
        return cartMapper.listByUser(userId);
    }

    public int count(Long userId) {
        return cartMapper.countByUser(userId);
    }

    /**
     * 加购。同一商品重复加购时累加数量，并以商品当前库存为上限。
     */
    public int add(Long userId, Long productId, Integer quantity) {
        int qty = quantity == null || quantity < 1 ? 1 : quantity;
        if (qty > MAX_QUANTITY) {
            throw new BizException(400, "单件商品最多买 " + MAX_QUANTITY + " 件");
        }
        Product product = productMapper.findById(productId);
        if (product == null || product.getShelfStatus() == 0) {
            throw new BizException(400, "商品已下架");
        }
        if (product.getStock() <= 0) {
            throw new BizException(400, "这件商品暂时缺货");
        }
        CartItem exist = cartMapper.findByUserAndProduct(userId, productId);
        int target = exist == null ? qty : exist.getQuantity() + qty;
        if (target > product.getStock()) {
            throw new BizException(400, "库存只剩 " + product.getStock() + " 件了");
        }
        if (exist == null) {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(target);
            cartMapper.insert(item);
        } else {
            cartMapper.updateQuantity(exist.getId(), userId, target);
        }
        return cartMapper.countByUser(userId);
    }

    public void updateQuantity(Long userId, Long id, Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new BizException(400, "数量至少为 1");
        }
        if (quantity > MAX_QUANTITY) {
            throw new BizException(400, "单件商品最多买 " + MAX_QUANTITY + " 件");
        }
        // 购物车记录只有几十条，直接取出列表按 id 找，顺便校验归属
        List<CartItem> items = cartMapper.listByUser(userId);
        CartItem target = items.stream().filter(i -> i.getId().equals(id)).findFirst().orElse(null);
        if (target == null) {
            throw new BizException(403, "购物车中没有该记录");
        }
        if (quantity > target.getStock()) {
            throw new BizException(400, "库存只剩 " + target.getStock() + " 件了");
        }
        cartMapper.updateQuantity(id, userId, quantity);
    }

    public void remove(Long userId, Long id) {
        cartMapper.deleteById(id, userId);
    }

    public void clear(Long userId) {
        List<CartItem> items = cartMapper.listByUser(userId);
        for (CartItem item : items) {
            cartMapper.deleteById(item.getId(), userId);
        }
    }
}
