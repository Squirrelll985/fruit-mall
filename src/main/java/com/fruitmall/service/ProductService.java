package com.fruitmall.service;

import com.fruitmall.common.BizException;
import com.fruitmall.common.PageResult;
import com.fruitmall.dto.ProductForm;
import com.fruitmall.entity.Product;
import com.fruitmall.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    /** 前台搜索：只看上架商品 */
    public PageResult<Product> search(String keyword, Long categoryId, String sort, int page, int size) {
        int p = Math.max(page, 1);
        long total = productMapper.countSearch(keyword, categoryId, null, 1);
        if (total == 0) {
            return PageResult.empty(p, size);
        }
        List<Product> list = productMapper.search(keyword, categoryId, null, 1, sort, (p - 1) * size, size);
        return new PageResult<>(list, total, p, size);
    }

    public Product detail(Long id) {
        Product product = productMapper.findById(id);
        if (product == null) {
            throw new BizException(404, "商品不存在或已下架");
        }
        return product;
    }

    public PageResult<Product> pageForShop(Long shopId, String keyword, Integer shelfStatus, int page, int size) {
        int p = Math.max(page, 1);
        long total = productMapper.countSearch(keyword, null, shopId, shelfStatus);
        if (total == 0) {
            return PageResult.empty(p, size);
        }
        List<Product> list = productMapper.search(keyword, null, shopId, shelfStatus, null, (p - 1) * size, size);
        return new PageResult<>(list, total, p, size);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(Long shopId, ProductForm form) {
        Product product = new Product();
        product.setShopId(shopId);
        fill(product, form);
        product.setShelfStatus(1);
        productMapper.insert(product);
        return product.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long shopId, ProductForm form) {
        if (form.getId() == null) {
            throw new BizException(400, "缺少商品编号");
        }
        Product old = productMapper.findById(form.getId());
        if (old == null || !old.getShopId().equals(shopId)) {
            throw new BizException(403, "只能修改本店铺的商品");
        }
        Product product = new Product();
        product.setId(form.getId());
        product.setShopId(shopId);
        fill(product, form);
        productMapper.update(product);
    }

    public void changeShelf(Long shopId, Long productId, Integer shelfStatus) {
        if (shelfStatus == null || (shelfStatus != 0 && shelfStatus != 1)) {
            throw new BizException(400, "上下架状态不合法");
        }
        int rows = productMapper.updateShelf(productId, shopId, shelfStatus);
        if (rows == 0) {
            throw new BizException(403, "只能操作本店铺的商品");
        }
    }

    public List<Product> lowStock(Long shopId, int threshold) {
        return productMapper.lowStock(shopId, threshold, 5);
    }

    /** 详情页下方的同类推荐，取销量靠前的几件，排除当前商品 */
    public List<Product> related(Long categoryId, Long selfId, int limit) {
        return productMapper.search(null, categoryId, null, 1, "sales", 0, limit + 1)
                .stream()
                .filter(item -> !item.getId().equals(selfId))
                .limit(limit)
                .toList();
    }

    private void fill(Product product, ProductForm form) {
        product.setCategoryId(form.getCategoryId());
        product.setName(form.getName().trim());
        product.setSubtitle(form.getSubtitle());
        product.setPrice(form.getPrice());
        // 原价没填或者比现价还低，就当没有划线价
        if (form.getOriginalPrice() != null && form.getOriginalPrice().compareTo(form.getPrice()) > 0) {
            product.setOriginalPrice(form.getOriginalPrice());
        } else {
            product.setOriginalPrice(null);
        }
        product.setUnit(form.getUnit() == null || form.getUnit().isBlank() ? "份" : form.getUnit());
        product.setStock(form.getStock());
        product.setOrigin(form.getOrigin());
        product.setDescription(form.getDescription());
        product.setCoverImage(form.getCoverImage() == null || form.getCoverImage().isBlank()
                ? "/img/default-fruit.png" : form.getCoverImage());
    }
}
