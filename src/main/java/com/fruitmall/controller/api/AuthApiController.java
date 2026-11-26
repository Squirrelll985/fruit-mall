package com.fruitmall.controller.api;

import com.fruitmall.common.Constants;
import com.fruitmall.common.Result;
import com.fruitmall.dto.LoginForm;
import com.fruitmall.dto.RegisterForm;
import com.fruitmall.entity.User;
import com.fruitmall.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final AuthService authService;

    public AuthApiController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginForm form, HttpSession session) {
        User user = authService.login(form.getUsername(), form.getPassword());
        session.setAttribute(Constants.SESSION_USER, user);
        session.setMaxInactiveInterval(2 * 60 * 60);

        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole());
        data.put("redirect", homeOf(user.getRole()));
        return Result.ok(data);
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@Valid @RequestBody RegisterForm form, HttpSession session) {
        User user = authService.register(form);
        session.setAttribute(Constants.SESSION_USER, user);
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("redirect", "/");
        return Result.ok(data);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.ok();
    }

    /** 三种角色登录后进不同的首页 */
    private String homeOf(String role) {
        if (Constants.ROLE_ADMIN.equals(role)) {
            return "/admin/dashboard";
        }
        if (Constants.ROLE_MERCHANT.equals(role)) {
            return "/merchant";
        }
        return "/";
    }
}
