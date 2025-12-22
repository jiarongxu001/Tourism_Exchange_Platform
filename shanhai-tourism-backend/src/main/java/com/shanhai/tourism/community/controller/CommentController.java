package com.shanhai.tourism.community.controller;

import com.shanhai.tourism.common.result.Result;
import com.shanhai.tourism.community.dto.CommentRequest;
import com.shanhai.tourism.community.dto.CommentResponse;
import com.shanhai.tourism.community.entity.Comment;
import com.shanhai.tourism.community.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论控制器
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Tag(name = "评论管理", description = "评论相关接口")
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "添加评论", description = "用户添加评论或回复")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Result<Comment> addComment(@Valid @RequestBody CommentRequest request) {
        Comment comment = commentService.addComment(request);
        return Result.success("评论成功", comment);
    }

    @Operation(summary = "删除评论", description = "删除评论")
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "获取评论列表（树形）", description = "获取目标的所有评论（树形结构）")
    @GetMapping("/tree")
    public Result<List<CommentResponse>> getCommentTree(
            @RequestParam Integer targetType,
            @RequestParam Long targetId) {
        List<CommentResponse> comments = commentService.getCommentTree(targetType, targetId);
        return Result.success(comments);
    }

    @Operation(summary = "获取评论列表（平铺）", description = "获取目标的所有评论（平铺结构）")
    @GetMapping("/list")
    public Result<List<CommentResponse>> getCommentList(
            @RequestParam Integer targetType,
            @RequestParam Long targetId) {
        List<CommentResponse> comments = commentService.getCommentList(targetType, targetId);
        return Result.success(comments);
    }
}
