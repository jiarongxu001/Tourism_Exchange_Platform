package com.shanhai.tourism.collection.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.collection.dto.CollectionRequest;
import com.shanhai.tourism.collection.dto.CollectionResponse;
import com.shanhai.tourism.collection.service.CollectionService;
import com.shanhai.tourism.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收藏控制器
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Tag(name = "收藏管理", description = "收藏相关接口")
@RestController
@RequestMapping("/api/collections")
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    @Operation(summary = "添加收藏", description = "用户收藏帖子或景点")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Result<Void> addCollection(@Valid @RequestBody CollectionRequest request) {
        collectionService.addCollection(request);
        return Result.success("收藏成功", null);
    }

    @Operation(summary = "取消收藏", description = "用户取消收藏")
    @DeleteMapping
    @PreAuthorize("isAuthenticated()")
    public Result<Void> removeCollection(
            @RequestParam Integer targetType,
            @RequestParam Long targetId) {
        collectionService.removeCollection(targetType, targetId);
        return Result.success("取消收藏成功", null);
    }

    @Operation(summary = "检查是否已收藏", description = "检查当前用户是否已收藏")
    @GetMapping("/check")
    public Result<Boolean> isCollected(
            @RequestParam Integer targetType,
            @RequestParam Long targetId) {
        boolean isCollected = collectionService.isCollected(targetType, targetId);
        return Result.success(isCollected);
    }

    @Operation(summary = "获取用户收藏列表（分页）", description = "获取当前用户的收藏列表")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public Result<Page<CollectionResponse>> getUserCollections(
            @RequestParam(required = false) Integer targetType,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<CollectionResponse> page = collectionService.getUserCollections(targetType, pageNum, pageSize);
        return Result.success(page);
    }

    @Operation(summary = "获取用户收藏列表（不分页）", description = "获取当前用户的所有收藏")
    @GetMapping("/list")
    @PreAuthorize("isAuthenticated()")
    public Result<List<CollectionResponse>> getUserCollectionList(
            @RequestParam(required = false) Integer targetType) {
        List<CollectionResponse> list = collectionService.getUserCollectionList(targetType);
        return Result.success(list);
    }

    @Operation(summary = "获取收藏夹列表", description = "获取当前用户的所有收藏夹")
    @GetMapping("/folders")
    @PreAuthorize("isAuthenticated()")
    public Result<List<String>> getFolders() {
        List<String> folders = collectionService.getFolders();
        return Result.success(folders);
    }
}
