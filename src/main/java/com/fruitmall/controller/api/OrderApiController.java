package com.fruitmall.controller.api;

import com.fruitmall.common.Constants;
import com.fruitmall.common.Result;
import com.fruitmall.dto.OrderSubmitForm;
import com.fruitmall.entity.User;
import com.fruitmall.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderApiController {

    private final OrderService orderService;

    public OrderApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** 提交订单，可能生成多张订单（按店铺拆单），返回订单 id 列表 */
    @PostMapping
    public Result<Map<String, Object>> submit(@Valid @RequestBody OrderSubmitForm form, HttpSession session) {
        Long userId = userId(session);
        List<Long> orderIds = orderService.submit(userId, form);
        Map<String, Object> data = new HashMap<>();
        data.put("orderIds", orderIds);
        data.put("redirect", "/orders");
        return Result.ok(data);
    }

    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id, HttpSession session) {
        orderService.pay(userId(session), id);
        return Result.ok();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, HttpSession session) {
        orderService.cancel(userId(session), id);
        return Result.ok();
    }

    @PostMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id, HttpSession session) {
        orderService.confirm(userId(session), id);
        return Result.ok();
    }

    private Long userId(HttpSession session) {
        return ((User) session.getAttribute(Constants.SESSION_USER)).getId();
    }
}
