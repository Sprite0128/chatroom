package com.chatroom.controller;

import com.chatroom.dto.Result;
import com.chatroom.dto.UserDTO;
import com.chatroom.entity.User;
import com.chatroom.service.UserService;
import com.chatroom.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 创建用户（仅管理员）
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserDTO> createUser(@RequestBody User user) {
        if (userService.existsByUsername(user.getUsername())) {
            return Result.error(400, "用户名已存在");
        }
        if (user.getEmail() != null && userService.existsByEmail(user.getEmail())) {
            return Result.error(400, "邮箱已被使用");
        }
        UserDTO created = userService.createUser(user);
        return Result.success("创建成功", created);
    }

    /**
     * 获取用户信息（本人或管理员）
     */
    @GetMapping("/{id}")
    public Result<UserDTO> getUser(@PathVariable Long id) {
        if (!SecurityUtils.isSelfOrAdmin(id)) {
            return Result.error(403, "没有权限访问该用户");
        }
        UserDTO user = userService.getUserById(id);
        return user != null ? Result.success(user) : Result.error(404, "用户不存在");
    }

    /**
     * 根据用户名获取用户（仅管理员）
     */
    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserDTO> getUserByUsername(@PathVariable String username) {
        UserDTO user = userService.getUserByUsername(username);
        return user != null ? Result.success(user) : Result.error(404, "用户不存在");
    }

    /**
     * 获取所有用户（仅管理员）
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return Result.success(users);
    }

    /**
     * 更新用户（本人或管理员）
     */
    @PutMapping("/{id}")
    public Result<UserDTO> updateUser(@PathVariable Long id, @RequestBody User user) {
        if (!SecurityUtils.isSelfOrAdmin(id)) {
            return Result.error(403, "没有权限更新该用户");
        }
        UserDTO updated = userService.updateUser(id, user);
        return Result.success("更新成功", updated);
    }

    /**
     * 删除用户（仅管理员）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功", null);
    }

    /**
     * 修改密码（本人）
     */
    @PostMapping("/{id}/change-password")
    public Result<Void> changePassword(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> request) {
        if (!SecurityUtils.isSelfOrAdmin(id)) {
            return Result.error(403, "没有权限修改该用户密码");
        }
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");
        if (oldPassword == null || newPassword == null) {
            return Result.error(400, "参数不完整");
        }
        try {
            userService.changePassword(id, oldPassword, newPassword);
            return Result.success("密码修改成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 审核通过用户（仅管理员）
     */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> approveUser(@PathVariable Long id) {
        try {
            userService.approveUser(id);
            return Result.success("审核通过", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 拒绝用户（仅管理员）
     */
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> rejectUser(@PathVariable Long id) {
        try {
            userService.rejectUser(id);
            return Result.success("已拒绝该用户", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 禁用/启用用户（仅管理员）
     */
    @PostMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> toggleUserStatus(@PathVariable Long id) {
        try {
            userService.toggleUserStatus(id);
            return Result.success("操作成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取待审核用户列表（仅管理员）
     */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<UserDTO>> getPendingUsers() {
        List<UserDTO> users = userService.getPendingUsers();
        return Result.success(users);
    }
}