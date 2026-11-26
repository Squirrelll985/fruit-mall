package com.fruitmall.controller;

import com.fruitmall.common.Constants;
import com.fruitmall.common.PageResult;
import com.fruitmall.dto.ShopOrderGroup;
import com.fruitmall.entity.CartItem;
import com.fruitmall.entity.Category;
import com.fruitmall.entity.Product;
import com.fruitmall.entity.Shop;
import com.fruitmall.entity.User;
import com.fruitmall.service.*;
import com.fruitmall.vo.StatsVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 页面路由。所有视图在这里集中分发，
 * 数据由 Service 查好后放进 Model，模板只负责展示。
 */
@Controller
public class PageController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final CartService cartService;
    private final OrderService orderService;
    private final AdminService adminService;
    private final ShopService shopService;
    private final AddressService addressService;

    public PageController(ProductService productService, CategoryService categoryService,
                          CartService cartService, OrderService orderService,
                          AdminService adminService, ShopService shopService,
                          AddressService addressService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.cartService = cartService;
        this.orderService = orderService;
        this.adminService = adminService;
        this.shopService = shopService;
        this.addressService = addressService;
    }

    @GetMapping("/")
    public String index(Model model, HttpSession session) {
        common(model, session);
        model.addAttribute("hotList", productService.search(null, null, "sales", 1, 8).getList());
        model.addAttribute("newList", productService.search(null, null, null, 1, 4).getList());
        model.addAttribute("categories", categoryService.listEnabled());
        return "index";
    }

    @GetMapping("/products")
    public String products(@RequestParam(required = false) String keyword,
                           @RequestParam(required = false) Long categoryId,
                           @RequestParam(required = false, defaultValue = "default") String sort,
                           @RequestParam(defaultValue = "1") int page,
                           Model model, HttpSession session) {
        common(model, session);
        PageResult<Product> result = productService.search(keyword, categoryId, sort, page, 8);
        model.addAttribute("result", result);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("sort", sort);
        model.addAttribute("categories", categoryService.listEnabled());
        model.addAttribute("queryPrefix", buildQuery(keyword, categoryId, sort));
        model.addAttribute("pageUrl", "/products?" + buildQuery(keyword, categoryId, sort) + "page=");
        return "product-list";
    }

    @GetMapping("/product/{id}")
    public String detail(@PathVariable Long id, Model model, HttpSession session) {
        common(model, session);
        Product product = productService.detail(id);
        model.addAttribute("product", product);
        model.addAttribute("shop", shopService.getById(product.getShopId()));
        model.addAttribute("related", productService.related(product.getCategoryId(), product.getId(), 4));
        return "product-detail";
    }

    @GetMapping("/cart")
    public String cart(Model model, HttpSession session) {
        common(model, session);
        User user = currentUser(session);
        List<CartItem> items = cartService.list(user.getId());
        model.addAttribute("items", items);
        model.addAttribute("total", items.stream()
                .map(CartItem::getSubtotal)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        return "cart";
    }

    @GetMapping("/order/confirm")
    public String confirm(@RequestParam(required = false) String itemIds,
                          Model model, HttpSession session, RedirectAttributes ra) {
        common(model, session);
        User user = currentUser(session);
        List<Long> ids = parseIds(itemIds);
        List<ShopOrderGroup> groups;
        try {
            groups = orderService.prepare(user.getId(), ids);
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
        model.addAttribute("groups", groups);
        model.addAttribute("addresses", addressService.listByUser(user.getId()));
        model.addAttribute("itemIds", itemIds == null ? "" : itemIds);
        java.math.BigDecimal goodsTotal = groups.stream()
                .map(ShopOrderGroup::getGoodsAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        java.math.BigDecimal freightTotal = groups.stream()
                .map(ShopOrderGroup::getFreight)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        model.addAttribute("goodsTotal", goodsTotal);
        model.addAttribute("freightTotal", freightTotal);
        model.addAttribute("payTotal", goodsTotal.add(freightTotal));
        return "order-confirm";
    }

    @GetMapping("/orders")
    public String orders(@RequestParam(required = false) String status,
                         @RequestParam(defaultValue = "1") int page,
                         Model model, HttpSession session) {
        common(model, session);
        User user = currentUser(session);
        model.addAttribute("result", orderService.pageByUser(user.getId(), status, page, 5));
        model.addAttribute("status", status == null ? "" : status);
        model.addAttribute("pageUrl", "/orders?" + (status == null || status.isBlank() ? "" : "status=" + status + "&") + "page=");
        return "order-list";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        if (session.getAttribute(Constants.SESSION_USER) != null) {
            return "redirect:/";
        }
        model.addAttribute("categories", categoryService.listEnabled());
        model.addAttribute("cartCount", 0);
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        if (session.getAttribute(Constants.SESSION_USER) != null) {
            return "redirect:/";
        }
        model.addAttribute("categories", categoryService.listEnabled());
        model.addAttribute("cartCount", 0);
        return "register";
    }

    @GetMapping("/merchant")
    public String merchantHome(Model model, HttpSession session) {
        common(model, session);
        Shop shop = shopService.getByMerchant(currentUser(session).getId());
        model.addAttribute("shop", shop);
        model.addAttribute("overview", adminService.shopOverview(shop.getId()));
        model.addAttribute("lowStock", productService.lowStock(shop.getId(), 20));
        model.addAttribute("trend", decorateTrend(orderService.shopTrend(shop.getId())));
        return "merchant/index";
    }

    @GetMapping("/merchant/products")
    public String merchantProducts(@RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) Integer shelfStatus,
                                   @RequestParam(defaultValue = "1") int page,
                                   Model model, HttpSession session) {
        common(model, session);
        Shop shop = shopService.getByMerchant(currentUser(session).getId());
        model.addAttribute("shop", shop);
        model.addAttribute("result", productService.pageForShop(shop.getId(), keyword, shelfStatus, page, 8));
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("shelfStatus", shelfStatus);
        model.addAttribute("categories", categoryService.listEnabled());
        model.addAttribute("pageUrl", "/merchant/products?" + (keyword == null || keyword.isBlank() ? "" : "keyword=" + keyword + "&")
                + (shelfStatus == null ? "" : "shelfStatus=" + shelfStatus + "&") + "page=");
        return "merchant/product-list";
    }

    @GetMapping("/merchant/product/form")
    public String merchantProductForm(@RequestParam(required = false) Long id,
                                      Model model, HttpSession session) {
        common(model, session);
        Shop shop = shopService.getByMerchant(currentUser(session).getId());
        model.addAttribute("shop", shop);
        model.addAttribute("product", id == null ? null : productService.detail(id));
        model.addAttribute("categories", categoryService.listEnabled());
        return "merchant/product-form";
    }

    @GetMapping("/merchant/orders")
    public String merchantOrders(@RequestParam(required = false) String status,
                                 @RequestParam(defaultValue = "1") int page,
                                 Model model, HttpSession session) {
        common(model, session);
        Shop shop = shopService.getByMerchant(currentUser(session).getId());
        model.addAttribute("shop", shop);
        model.addAttribute("result", orderService.pageByShop(shop.getId(), status, page, 5));
        model.addAttribute("status", status == null ? "" : status);
        model.addAttribute("pageUrl", "/merchant/orders?" + (status == null || status.isBlank() ? "" : "status=" + status + "&") + "page=");
        return "merchant/order-list";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model, HttpSession session) {
        common(model, session);
        StatsVO stats = adminService.overview();
        model.addAttribute("stats", stats);
        model.addAttribute("users", adminService.pageUsers(null, null, 1, 5).getList());
        model.addAttribute("orders", orderService.pageAll(null, null, 1, 5).getList());
        model.addAttribute("trend", decorateTrend(stats.getTrend()));
        return "admin/index";
    }

    @GetMapping("/admin/users")
    public String adminUsers(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String role,
                             @RequestParam(defaultValue = "1") int page,
                             Model model, HttpSession session) {
        common(model, session);
        model.addAttribute("result", adminService.pageUsers(keyword, role, page, 8));
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("role", role == null ? "" : role);
        model.addAttribute("pageUrl", "/admin/users?" + (keyword == null || keyword.isBlank() ? "" : "keyword=" + keyword + "&")
                + (role == null || role.isBlank() ? "" : "role=" + role + "&") + "page=");
        return "admin/user-list";
    }

    @GetMapping("/admin/categories")
    public String adminCategories(Model model, HttpSession session) {
        common(model, session);
        model.addAttribute("categories", adminService.listCategories());
        return "admin/category-list";
    }

    @GetMapping("/admin/orders")
    public String adminOrders(@RequestParam(required = false) String status,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(defaultValue = "1") int page,
                              Model model, HttpSession session) {
        common(model, session);
        model.addAttribute("result", orderService.pageAll(status, keyword, page, 8));
        model.addAttribute("status", status == null ? "" : status);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("pageUrl", "/admin/orders?" + (status == null || status.isBlank() ? "" : "status=" + status + "&")
                + (keyword == null || keyword.isBlank() ? "" : "keyword=" + keyword + "&") + "page=");
        return "admin/order-list";
    }

    private void common(Model model, HttpSession session) {
        User user = (User) session.getAttribute(Constants.SESSION_USER);
        model.addAttribute("loginUser", user);
        model.addAttribute("cartCount", user == null ? 0 : cartService.count(user.getId()));
        model.addAttribute("categories", categoryService.listEnabled());
    }

    private User currentUser(HttpSession session) {
        return (User) session.getAttribute(Constants.SESSION_USER);
    }

    private List<Long> parseIds(String itemIds) {
        if (itemIds == null || itemIds.isBlank()) {
            return List.of();
        }
        return java.util.Arrays.stream(itemIds.split(","))
                .filter(s -> s.matches("\\d+"))
                .map(Long::valueOf)
                .toList();
    }

    private String buildQuery(String keyword, Long categoryId, String sort) {
        StringBuilder sb = new StringBuilder();
        if (keyword != null && !keyword.isBlank()) {
            sb.append("keyword=").append(URLEncoder.encode(keyword, StandardCharsets.UTF_8)).append("&");
        }
        if (categoryId != null) {
            sb.append("categoryId=").append(categoryId).append("&");
        }
        if (sort != null && !sort.isBlank()) {
            sb.append("sort=").append(sort).append("&");
        }
        return sb.toString();
    }

    /**
     * 把近 7 日成交金额换算成柱状图的高度百分比。
     * 放在 Java 里算而不是写进模板，是为了避免模板里出现一长串 SpEL 运算。
     */
    private List<java.util.Map<String, Object>> decorateTrend(List<java.util.Map<String, Object>> trend) {
        if (trend == null) {
            return List.of();
        }
        double max = 1;
        for (var row : trend) {
            Object value = row.get("amount");
            max = Math.max(max, value == null ? 0 : Double.parseDouble(String.valueOf(value)));
        }
        for (var row : trend) {
            Object value = row.get("amount");
            double amount = value == null ? 0 : Double.parseDouble(String.valueOf(value));
            row.put("bar", (int) Math.round(amount * 100 / max));
            row.put("amountText", String.format("%.2f", amount));
            Object count = row.get("orderCount");
            row.put("countText", count == null ? "0" : String.valueOf(count));
        }
        return trend;
    }
}
