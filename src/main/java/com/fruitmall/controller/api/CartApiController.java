package com.fruitmall.controller.api;

import com.fruitmall.common.Constants;
import com.fruitmall.common.Result;
import com.fruitmall.dto.CartAddForm;
import com.fruitmall.entity.CartItem;
import com.fruitmall.entity.User;
import com.fruitmall.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartApiController {

    private final CartService cartService;

    public CartApiController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public Result<List<CartItem>> list(HttpSession session) {
        return Result.ok(cartService.list(userId(session)));
    }

    /** 加购。返回最新件数，前端用来刷新头部角标 */
    @PostMapping
    public Result<Map<String, Object>> add(@RequestBody CartAddForm form, HttpSession session) {
        int count = cartService.add(userId(session), form.getProductId(), form.getQuantity());
        Map<String, Object> data = new HashMap<>();
        data.put("cartCount", count);
        return Result.ok(data);
    }

    @PutMapping("/{id}")
    public Result<Map<String, Object>> update(@PathVariable Long id,
                                              @RequestParam Integer quantity,
                                              HttpSession session) {
        cartService.updateQuantity(userId(session), id, quantity);
        Map<String, Object> data = new HashMap<>();
        data.put("cartCount", cartService.count(userId(session)));
        return Result.ok(data);
    }

    @DeleteMapping("/{id}")
    public Result<Map<String, Object>> remove(@PathVariable Long id, HttpSession session) {
        cartService.remove(userId(session), id);
        Map<String, Object> data = new HashMap<>();
        data.put("cartCount", cartService.count(userId(session)));
        return Result.ok(data);
    }

    private Long userId(HttpSession session) {
        return ((User) session.getAttribute(Constants.SESSION_USER)).getId();
    }
}
