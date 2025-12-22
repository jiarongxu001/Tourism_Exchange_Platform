package com.shanhai.tourism.community.controller;

import com.shanhai.tourism.common.result.Result;
import com.shanhai.tourism.community.service.LikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 点赞控制器
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Tag(name = "点赞管理", description = "点赞相关接口")
@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @Operation(summary = "点赞", description = "用户点赞帖子/评论/景点")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Result<Void> like(
            @RequestParam Integer targetType,
            @RequestParam Long targetId) {
        likeService.like(targetType, targetId);
        return Result.success("点赞成功", null);
    }

    @Operation(summary = "取消点赞", description = "用户取消点赞")
    @DeleteMapping
    @PreAuthorize("isAuthenticated()")
    public Result<Void> unlike(
            @RequestParam Integer targetType,
            @RequestParam Long targetId) {
        likeService.unlike(targetType, targetId);
        return Result.success("取消点赞成功", null);
    }

    @Operation(summary = "检查是否已点赞", description = "检查当前用户是否已点赞")
    @GetMapping("/check")
    public Result<Boolean> isLiked(
            @RequestParam Integer targetType,
            @RequestParam Long targetId) {
        boolean isLiked = likeService.isLiked(targetType, targetId);
        return Result.success(isLiked);
    }
}
