package com.fruitmall.config;

import com.fruitmall.common.Constants;
import com.fruitmall.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 登录与角色校验拦截器。
 * 页面请求被拦下时重定向到登录页并带上 redirect 参数；
 * 接口请求直接返回 4010，由前端统一跳转。
 */
public class AuthInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }

        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(Constants.SESSION_USER);

        if (user == null) {
            return reject(request, response, "请先登录");
        }

        RequireRole requireRole = method.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = method.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null && requireRole.value().length > 0) {
            boolean allowed = Arrays.asList(requireRole.value()).contains(user.getRole());
            if (!allowed) {
                log.info("用户 {} 越权访问 {}", user.getUsername(), request.getRequestURI());
                return reject(request, response, "没有访问该功能的权限");
            }
        }
        return true;
    }

    private boolean reject(HttpServletRequest request, HttpServletResponse response, String msg)
            throws Exception {
        String uri = request.getRequestURI();
        boolean api = uri.startsWith("/api/");
        if (api) {
            response.setStatus(200);
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter writer = response.getWriter();
            writer.write("{\"code\":4010,\"msg\":\"" + msg + "\",\"data\":null}");
            writer.flush();
            return false;
        }
        String target = request.getQueryString() == null ? uri : uri + "?" + request.getQueryString();
        response.sendRedirect("/login?redirect=" + URLEncoder.encode(target, StandardCharsets.UTF_8));
        return false;
    }
}
