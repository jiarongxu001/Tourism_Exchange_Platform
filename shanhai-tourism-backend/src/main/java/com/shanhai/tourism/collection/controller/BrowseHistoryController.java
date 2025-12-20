package com.shanhai.tourism.collection.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.collection.dto.BrowseHistoryResponse;
import com.shanhai.tourism.collection.service.BrowseHistoryService;
import com.shanhai.tourism.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 浏览历史控制器
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Tag(name = "浏览历史管理", description = "浏览历史相关接口")
@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class BrowseHistoryController {

    private final BrowseHistoryService browseHistoryService;

    @Operation(summary = "添加浏览历史", description = "记录用户浏览行为")
    @PostMapping
    public Result<Void> addBrowseHistory(
            @RequestParam Integer targetType,
            @RequestParam Long targetId) {
        browseHistoryService.addBrowseHistory(targetType, targetId);
        return Result.success("记录成功", null);
    }

    @Operation(summary = "获取浏览历史（分页）", description = "获取当前用户的浏览历史")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public Result<Page<BrowseHistoryResponse>> getUserBrowseHistory(
            @RequestParam(required = false) Integer targetType,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<BrowseHistoryResponse> page = browseHistoryService.getUserBrowseHistory(targetType, pageNum, pageSize);
        return Result.success(page);
    }

    @Operation(summary = "获取浏览历史（不分页）", description = "获取当前用户的所有浏览历史")
    @GetMapping("/list")
    @PreAuthorize("isAuthenticated()")
    public Result<List<BrowseHistoryResponse>> getUserBrowseHistoryList(
            @RequestParam(required = false) Integer targetType) {
        List<BrowseHistoryResponse> list = browseHistoryService.getUserBrowseHistoryList(targetType);
        return Result.success(list);
    }

    @Operation(summary = "清除浏览历史", description = "清除指定类型或全部浏览历史")
    @DeleteMapping("/clear")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> clearHistory(@RequestParam(required = false) Integer targetType) {
        browseHistoryService.clearHistory(targetType);
        return Result.success("清除成功", null);
    }

    @Operation(summary = "删除单条浏览历史", description = "删除指定的浏览历史记录")
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> deleteHistory(@PathVariable Long id) {
        browseHistoryService.deleteHistory(id);
        return Result.success("删除成功", null);
    }
}
