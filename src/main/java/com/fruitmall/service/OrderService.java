package com.fruitmall.service;

import com.fruitmall.common.BizException;
import com.fruitmall.common.Constants;
import com.fruitmall.common.PageResult;
import com.fruitmall.dto.OrderSubmitForm;
import com.fruitmall.dto.ShopOrderGroup;
import com.fruitmall.entity.CartItem;
import com.fruitmall.entity.Order;
import com.fruitmall.entity.OrderItem;
import com.fruitmall.mapper.CartMapper;
import com.fruitmall.mapper.OrderItemMapper;
import com.fruitmall.mapper.OrderMapper;
import com.fruitmall.mapper.ProductMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    /** 单笔满 39 元免运费，不满收 5 元；运费按店铺分别计算 */
    private static final BigDecimal FREE_FREIGHT_LINE = new BigDecimal("39.00");
    private static final BigDecimal FREIGHT = new BigDecimal("5.00");

    private static final DateTimeFormatter NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;

    public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper,
                        CartMapper cartMapper, ProductMapper productMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
    }

    /**
     * 结算页的数据准备：把勾选的购物车记录按店铺分组，
     * 同时校验上架状态与库存，避免用户在结算页停留期间商品被下架。
     */
    public List<ShopOrderGroup> prepare(Long userId, List<Long> itemIds) {
        List<CartItem> cartItems = cartMapper.listByUser(userId);
        if (itemIds != null && !itemIds.isEmpty()) {
            cartItems.removeIf(item -> !itemIds.contains(item.getId()));
        }
        if (cartItems.isEmpty()) {
            throw new BizException("购物车是空的，先去挑几样水果吧");
        }

        Map<Long, ShopOrderGroup> grouped = new LinkedHashMap<>();
        for (CartItem item : cartItems) {
            if (item.getShelfStatus() == null || item.getShelfStatus() == 0) {
                throw new BizException("「" + item.getProductName() + "」已下架，请从购物车移除");
            }
            if (item.getQuantity() > item.getStock()) {
                throw new BizException("「" + item.getProductName() + "」库存只剩 " + item.getStock() + " 件");
            }
            ShopOrderGroup group = grouped.computeIfAbsent(item.getShopId(), shopId -> {
                ShopOrderGroup g = new ShopOrderGroup();
                g.setShopId(shopId);
                g.setShopName(item.getShopName());
                return g;
            });
            group.getItems().add(item);
            group.setGoodsAmount(group.getGoodsAmount().add(item.getSubtotal()));
        }
        for (ShopOrderGroup group : grouped.values()) {
            if (group.getGoodsAmount().compareTo(FREE_FREIGHT_LINE) >= 0) {
                group.setFreight(BigDecimal.ZERO);
            } else {
                group.setFreight(FREIGHT);
            }
        }
        return new ArrayList<>(grouped.values());
    }

    /**
     * 下单。整段在一个事务里：插订单、插明细、扣库存、清购物车。
     * 扣库存放在最后且带 stock >= quantity 条件，任何一件扣不动都回滚。
     */
    @Transactional(rollbackFor = Exception.class)
    public List<Long> submit(Long userId, OrderSubmitForm form) {
        List<ShopOrderGroup> groups = prepare(userId, form.getItemIds());
        List<Long> orderIds = new ArrayList<>();
        String timePart = LocalDateTime.now().format(NO_FORMAT);

        for (int index = 0; index < groups.size(); index++) {
            ShopOrderGroup group = groups.get(index);
            Order order = new Order();
            order.setOrderNo(timePart + String.format("%03d", ThreadLocalRandom.current().nextInt(1000))
                    + String.format("%02d", index));
            order.setUserId(userId);
            order.setShopId(group.getShopId());
            order.setTotalAmount(group.getGoodsAmount());
            order.setFreight(group.getFreight());
            order.setPayAmount(group.getPayAmount());
            order.setStatus(Constants.STATUS_PENDING_PAY);
            order.setReceiverName(form.getReceiverName().trim());
            order.setReceiverPhone(form.getReceiverPhone().trim());
            order.setReceiverAddress(form.getReceiverAddress().trim());
            order.setRemark(form.getRemark());
            orderMapper.insert(order);

            List<OrderItem> details = new ArrayList<>();
            for (CartItem item : group.getItems()) {
                OrderItem detail = new OrderItem();
                detail.setOrderId(order.getId());
                detail.setProductId(item.getProductId());
                detail.setProductName(item.getProductName());
                detail.setProductImage(item.getCoverImage());
                detail.setPrice(item.getPrice());
                detail.setQuantity(item.getQuantity());
                detail.setSubtotal(item.getSubtotal());
                details.add(detail);

                int rows = productMapper.decreaseStock(item.getProductId(), item.getQuantity());
                if (rows == 0) {
                    throw new BizException("「" + item.getProductName() + "」库存不足，请调整数量后重新下单");
                }
                cartMapper.deleteById(item.getId(), userId);
            }
            orderItemMapper.batchInsert(details);
            orderIds.add(order.getId());
            log.info("用户 {} 提交订单 {}，金额 {}", userId, order.getOrderNo(), order.getPayAmount());
        }
        return orderIds;
    }

    public void pay(Long userId, Long orderId) {
        Order order = mustOwn(userId, orderId);
        if (!Constants.STATUS_PENDING_PAY.equals(order.getStatus())) {
            throw new BizException(409, "订单当前状态不能支付");
        }
        int rows = orderMapper.updateStatus(orderId, Constants.STATUS_PENDING_PAY,
                Constants.STATUS_PAID, LocalDateTime.now(), null);
        if (rows == 0) {
            throw new BizException(409, "订单状态已变化，请刷新后重试");
        }
    }

    /** 取消订单：只有待付款能取消，取消时把库存还回去 */
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, Long orderId) {
        Order order = mustOwn(userId, orderId);
        if (!Constants.STATUS_PENDING_PAY.equals(order.getStatus())) {
            throw new BizException(409, "只有待付款的订单可以取消");
        }
        int rows = orderMapper.updateStatus(orderId, Constants.STATUS_PENDING_PAY,
                Constants.STATUS_CANCELLED, null, null);
        if (rows == 0) {
            throw new BizException(409, "订单状态已变化，请刷新后重试");
        }
        for (OrderItem item : orderItemMapper.listByOrderId(orderId)) {
            productMapper.increaseStock(item.getProductId(), item.getQuantity());
        }
    }

    public void confirm(Long userId, Long orderId) {
        Order order = mustOwn(userId, orderId);
        if (!Constants.STATUS_SHIPPED.equals(order.getStatus())) {
            throw new BizException(409, "订单还没发货，暂时不能确认收货");
        }
        int rows = orderMapper.updateStatus(orderId, Constants.STATUS_SHIPPED,
                Constants.STATUS_FINISHED, null, null);
        if (rows == 0) {
            throw new BizException(409, "订单状态已变化，请刷新后重试");
        }
    }

    /** 商家发货，只允许操作自己店铺的订单 */
    public void ship(Long shopId, Long orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null || !order.getShopId().equals(shopId)) {
            throw new BizException(403, "订单不存在或不属于本店铺");
        }
        if (!Constants.STATUS_PAID.equals(order.getStatus())) {
            throw new BizException(409, "只有已付款的订单可以发货");
        }
        int rows = orderMapper.updateStatus(orderId, Constants.STATUS_PAID,
                Constants.STATUS_SHIPPED, null, LocalDateTime.now());
        if (rows == 0) {
            throw new BizException(409, "订单状态已变化，请刷新后重试");
        }
    }

    public PageResult<Order> pageByUser(Long userId, String status, int page, int size) {
        int p = Math.max(page, 1);
        long total = orderMapper.countByUser(userId, status);
        if (total == 0) {
            return PageResult.empty(p, size);
        }
        List<Order> list = orderMapper.pageByUser(userId, status, (p - 1) * size, size);
        list.forEach(order -> order.setItems(orderItemMapper.listByOrderId(order.getId())));
        return new PageResult<>(list, total, p, size);
    }

    public PageResult<Order> pageByShop(Long shopId, String status, int page, int size) {
        int p = Math.max(page, 1);
        long total = orderMapper.countByShop(shopId, status);
        if (total == 0) {
            return PageResult.empty(p, size);
        }
        List<Order> list = orderMapper.pageByShop(shopId, status, (p - 1) * size, size);
        list.forEach(order -> order.setItems(orderItemMapper.listByOrderId(order.getId())));
        return new PageResult<>(list, total, p, size);
    }

    public PageResult<Order> pageAll(String status, String keyword, int page, int size) {
        int p = Math.max(page, 1);
        long total = orderMapper.countAll(status, keyword);
        if (total == 0) {
            return PageResult.empty(p, size);
        }
        List<Order> list = orderMapper.pageAll(status, keyword, (p - 1) * size, size);
        list.forEach(order -> order.setItems(orderItemMapper.listByOrderId(order.getId())));
        return new PageResult<>(list, total, p, size);
    }

    /** 商家看板的近 7 日成交趋势 */
    public List<java.util.Map<String, Object>> shopTrend(Long shopId) {
        return orderMapper.trend7Days(shopId);
    }

    public Order detail(Long orderId) {        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new BizException(404, "订单不存在");
        }
        order.setItems(orderItemMapper.listByOrderId(orderId));
        return order;
    }

    private Order mustOwn(Long userId, Long orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException(403, "订单不存在或无权操作");
        }
        return order;
    }
}
