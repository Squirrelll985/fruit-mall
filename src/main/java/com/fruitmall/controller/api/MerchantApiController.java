package com.fruitmall.controller.api;

import com.fruitmall.common.Constants;
import com.fruitmall.common.Result;
import com.fruitmall.config.RequireRole;
import com.fruitmall.dto.ProductForm;
import com.fruitmall.entity.Shop;
import com.fruitmall.entity.User;
import com.fruitmall.service.FileService;
import com.fruitmall.service.OrderService;
import com.fruitmall.service.ProductService;
import com.fruitmall.service.ShopService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/merchant")
@RequireRole(Constants.ROLE_MERCHANT)
public class MerchantApiController {

    private final ProductService productService;
    private final OrderService orderService;
    private final FileService fileService;
    private final ShopService shopService;

    public MerchantApiController(ProductService productService, OrderService orderService,
                                 FileService fileService, ShopService shopService) {
        this.productService = productService;
        this.orderService = orderService;
        this.fileService = fileService;
        this.shopService = shopService;
    }

    @PostMapping("/products")
    public Result<Map<String, Object>> create(@Valid @RequestBody ProductForm form, HttpSession session) {
        Long productId = productService.create(shopOf(session).getId(), form);
        Map<String, Object> data = new HashMap<>();
        data.put("id", productId);
        return Result.ok(data);
    }

    @PutMapping("/products/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ProductForm form, HttpSession session) {
        form.setId(id);
        productService.update(shopOf(session).getId(), form);
        return Result.ok();
    }

    @PutMapping("/products/{id}/shelf")
    public Result<Void> shelf(@PathVariable Long id, @RequestParam Integer shelfStatus, HttpSession session) {
        productService.changeShelf(shopOf(session).getId(), id, shelfStatus);
        return Result.ok();
    }

    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        String url = fileService.saveImage(file);
        Map<String, Object> data = new HashMap<>();
        data.put("url", url);
        return Result.ok(data);
    }

    @PostMapping("/orders/{id}/ship")
    public Result<Void> ship(@PathVariable Long id, HttpSession session) {
        orderService.ship(shopOf(session).getId(), id);
        return Result.ok();
    }

    private Shop shopOf(HttpSession session) {
        User user = (User) session.getAttribute(Constants.SESSION_USER);
        return shopService.getByMerchant(user.getId());
    }
}
