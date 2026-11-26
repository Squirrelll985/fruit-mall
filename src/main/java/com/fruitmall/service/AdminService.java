package com.fruitmall.service;

import com.fruitmall.common.BizException;
import com.fruitmall.common.Constants;
import com.fruitmall.common.PageResult;
import com.fruitmall.dto.CategoryForm;
import com.fruitmall.entity.Category;
import com.fruitmall.entity.Shop;
import com.fruitmall.entity.User;
import com.fruitmall.mapper.*;
import com.fruitmall.vo.StatsVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员的用户管理、分类维护和看板统计。
 * 这三块都只服务后台，放在一起比拆三个 Service 更好找。
 */
@Service
public class AdminService {

    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final ShopMapper shopMapper;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;

    public AdminService(UserMapper userMapper, CategoryMapper categoryMapper, ShopMapper shopMapper,
                        ProductMapper productMapper, OrderMapper orderMapper) {
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
        this.shopMapper = shopMapper;
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
    }

    public PageResult<User> pageUsers(String keyword, String role, int page, int size) {
        int p = Math.max(page, 1);
        long total = userMapper.countList(keyword, role);
        if (total == 0) {
            return PageResult.empty(p, size);
        }
        List<User> users = userMapper.pageList(keyword, role, (p - 1) * size, size);
        for (User user : users) {
            if (Constants.ROLE_MERCHANT.equals(user.getRole())) {
                Shop shop = shopMapper.findByMerchantId(user.getId());
                user.setShopName(shop == null ? "（未开店）" : shop.getShopName());
            }
        }
        return new PageResult<>(users, total, p, size);
    }

    /** 启用/禁用账号。管理员不能禁用自己，否则下一次登录就进不来了 */
    public void changeUserStatus(Long operatorId, Long userId, Integer status) {
        if (operatorId.equals(userId)) {
            throw new BizException("不能修改自己的账号状态");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        userMapper.updateStatus(userId, status == null || status == 0 ? 0 : 1);
    }

    public List<Category> listCategories() {
        return categoryMapper.listWithCount();
    }

    public List<Category> listEnabledCategories() {
        return categoryMapper.listEnabled();
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveCategory(CategoryForm form) {
        if (form.getName() == null || form.getName().isBlank()) {
            throw new BizException(400, "分类名称不能为空");
        }
        Category category = new Category();
        category.setName(form.getName().trim());
        category.setSortNo(form.getSortNo() == null ? 99 : form.getSortNo());
        category.setIcon(form.getIcon());
        category.setStatus(form.getStatus() == null ? 1 : form.getStatus());
        if (form.getId() == null) {
            categoryMapper.insert(category);
        } else {
            category.setId(form.getId());
            categoryMapper.update(category);
        }
    }

    /** 分类下还有商品时不允许删除，否则商品会变成孤儿数据 */
    public void deleteCategory(Long id) {
        long count = categoryMapper.countProducts(id);
        if (count > 0) {
            throw new BizException("该分类下还有 " + count + " 个商品，请先转移或删除商品");
        }
        categoryMapper.deleteById(id);
    }

    public StatsVO overview() {
        StatsVO vo = new StatsVO();
        vo.setUserCount(userMapper.countAll());
        vo.setProductCount(productMapper.countAll());
        vo.setOrderCount(orderMapper.countAll(null, null));
        vo.setPendingPay(orderMapper.countByStatus(Constants.STATUS_PENDING_PAY, null));
        vo.setPendingShip(orderMapper.countByStatus(Constants.STATUS_PAID, null));
        BigDecimal amount = orderMapper.sumPayAmount(null);
        vo.setSalesAmount(amount == null ? BigDecimal.ZERO : amount);

        List<Map<String, Object>> trend = orderMapper.trend7Days(null);
        vo.setTrend(trend);
        if (!trend.isEmpty()) {
            Object last = trend.get(trend.size() - 1).get("orderCount");
            vo.setTodayOrders(last == null ? 0L : Long.parseLong(String.valueOf(last)));
        }
        vo.setCategoryShare(orderMapper.salesByCategory(null));
        return vo;
    }

    /** 商家侧的简版看板，只统计自己店铺 */
    public Map<String, Object> shopOverview(Long shopId) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("productCount", productMapper.countByShop(shopId, null));
        map.put("onSaleCount", productMapper.countByShop(shopId, 1));
        map.put("orderCount", orderMapper.countByShop(shopId, null));
        map.put("pendingShip", orderMapper.countByShop(shopId, Constants.STATUS_PAID));
        BigDecimal amount = orderMapper.sumPayAmount(shopId);
        map.put("salesAmount", amount == null ? BigDecimal.ZERO : amount);
        return map;
    }
}
