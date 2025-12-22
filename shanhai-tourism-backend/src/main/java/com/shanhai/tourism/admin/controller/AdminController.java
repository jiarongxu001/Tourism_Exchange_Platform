package com.shanhai.tourism.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.admin.dto.*;
import com.shanhai.tourism.admin.entity.Category;
import com.shanhai.tourism.admin.service.AdminService;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.common.result.Result;
import com.shanhai.tourism.community.entity.Post;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ==================== 用户管理 ====================

    /**
     * 获取用户列表
     */
    @GetMapping("/users")
    public Result<IPage<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer roleId) {

        Page<User> page = new Page<>(current, size);
        IPage<User> result = adminService.getUserList(page, keyword, status, roleId);
        return Result.success(result);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/users/{userId}")
    public Result<User> getUserDetail(@PathVariable Long userId) {
        User user = adminService.getUserDetail(userId);
        return Result.success(user);
    }

    /**
     * 禁用/启用用户
     */
    @PutMapping("/users/{userId}/status")
    public Result<Void> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam Integer status) {
        adminService.updateUserStatus(userId, status);
        return Result.success();
    }

    // ==================== 景点审核 ====================

    /**
     * 获取待审核景点列表
     */
    @GetMapping("/attractions/pending")
    public Result<IPage<Attraction>> getPendingAttractions(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {

        Page<Attraction> page = new Page<>(current, size);
        IPage<Attraction> result = adminService.getPendingAttractions(page);
        return Result.success(result);
    }

    /**
     * 审核景点
     */
    @PostMapping("/attractions/{attractionId}/audit")
    public Result<Void> auditAttraction(
            @PathVariable Long attractionId,
            @Valid @RequestBody AuditRequest request) {
        adminService.auditAttraction(attractionId, request);
        return Result.success();
    }

    // ==================== 帖子审核 ====================

    /**
     * 获取待审核帖子列表
     */
    @GetMapping("/posts/pending")
    public Result<IPage<Post>> getPendingPosts(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {

        Page<Post> page = new Page<>(current, size);
        IPage<Post> result = adminService.getPendingPosts(page);
        return Result.success(result);
    }

    /**
     * 审核帖子
     */
    @PostMapping("/posts/{postId}/audit")
    public Result<Void> auditPost(
            @PathVariable Long postId,
            @Valid @RequestBody AuditRequest request) {
        adminService.auditPost(postId, request);
        return Result.success();
    }

    // ==================== 数据统计 ====================

    /**
     * 获取系统统计数据
     */
    @GetMapping("/statistics/system")
    public Result<SystemStatistics> getSystemStatistics() {
        SystemStatistics statistics = adminService.getSystemStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取用户统计数据
     */
    @GetMapping("/statistics/users")
    public Result<UserStatistics> getUserStatistics() {
        UserStatistics statistics = adminService.getUserStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取景点统计数据
     */
    @GetMapping("/statistics/attractions")
    public Result<AttractionStatistics> getAttractionStatistics() {
        AttractionStatistics statistics = adminService.getAttractionStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取帖子统计数据
     */
    @GetMapping("/statistics/posts")
    public Result<PostStatistics> getPostStatistics() {
        PostStatistics statistics = adminService.getPostStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取访问趋势数据
     */
    @GetMapping("/statistics/visit-trend")
    public Result<List<VisitTrendDTO>> getVisitTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        List<VisitTrendDTO> trend = adminService.getVisitTrend(days);
        return Result.success(trend);
    }

    // ==================== 分类管理 ====================

    /**
     * 获取分类列表
     */
    @GetMapping("/categories")
    public Result<IPage<Category>> getCategoryList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {

        Page<Category> page = new Page<>(current, size);
        IPage<Category> result = adminService.getCategoryList(page, keyword);
        return Result.success(result);
    }

    /**
     * 获取所有启用的分类
     */
    @GetMapping("/categories/enabled")
    public Result<List<Category>> getAllEnabledCategories() {
        List<Category> categories = adminService.getAllEnabledCategories();
        return Result.success(categories);
    }

    /**
     * 创建分类
     */
    @PostMapping("/categories")
    public Result<Void> createCategory(@RequestBody Category category) {
        adminService.createCategory(category);
        return Result.success();
    }

    /**
     * 更新分类
     */
    @PutMapping("/categories/{categoryId}")
    public Result<Void> updateCategory(
            @PathVariable Long categoryId,
            @RequestBody Category category) {
        category.setId(categoryId);
        adminService.updateCategory(category);
        return Result.success();
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/categories/{categoryId}")
    public Result<Void> deleteCategory(@PathVariable Long categoryId) {
        adminService.deleteCategory(categoryId);
        return Result.success();
    }
}
