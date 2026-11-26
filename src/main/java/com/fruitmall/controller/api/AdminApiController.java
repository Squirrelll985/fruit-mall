package com.fruitmall.controller.api;

import com.fruitmall.common.Constants;
import com.fruitmall.common.Result;
import com.fruitmall.config.RequireRole;
import com.fruitmall.dto.CategoryForm;
import com.fruitmall.entity.User;
import com.fruitmall.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequireRole(Constants.ROLE_ADMIN)
public class AdminApiController {

    private final AdminService adminService;

    public AdminApiController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status, HttpSession session) {
        User operator = (User) session.getAttribute(Constants.SESSION_USER);
        adminService.changeUserStatus(operator.getId(), id, status);
        return Result.ok();
    }

    @PostMapping("/categories")
    public Result<Void> createCategory(@RequestBody CategoryForm form) {
        form.setId(null);
        adminService.saveCategory(form);
        return Result.ok();
    }

    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody CategoryForm form) {
        form.setId(id);
        adminService.saveCategory(form);
        return Result.ok();
    }

    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        adminService.deleteCategory(id);
        return Result.ok();
    }
}
