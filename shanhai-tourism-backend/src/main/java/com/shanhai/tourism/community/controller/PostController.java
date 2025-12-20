package com.shanhai.tourism.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.common.result.Result;
import com.shanhai.tourism.community.dto.PostAuditRequest;
import com.shanhai.tourism.community.dto.PostQueryRequest;
import com.shanhai.tourism.community.dto.PostRequest;
import com.shanhai.tourism.community.dto.PostResponse;
import com.shanhai.tourism.community.entity.Post;
import com.shanhai.tourism.community.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 帖子控制器
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Tag(name = "帖子管理", description = "帖子相关接口")
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @Operation(summary = "发布帖子", description = "用户发布新帖子")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Result<Post> createPost(@Valid @RequestBody PostRequest request) {
        Post post = postService.createPost(request);
        return Result.success("发布成功", post);
    }

    @Operation(summary = "更新帖子", description = "更新帖子信息")
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Result<Post> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody PostRequest request) {
        request.setId(id);
        Post post = postService.updatePost(request);
        return Result.success("更新成功", post);
    }

    @Operation(summary = "删除帖子", description = "删除帖子")
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "查询帖子详情", description = "根据ID查询帖子详情")
    @GetMapping("/{id}")
    public Result<PostResponse> getPostById(@PathVariable Long id) {
        // 增加浏览次数
        postService.incrementViewCount(id);

        PostResponse post = postService.getPostById(id);
        return Result.success(post);
    }

    @Operation(summary = "分页查询帖子列表", description = "支持多条件筛选和排序")
    @GetMapping
    public Result<Page<PostResponse>> pagePost(PostQueryRequest request) {
        Page<PostResponse> page = postService.pagePost(request);
        return Result.success(page);
    }

    @Operation(summary = "审核帖子", description = "管理员审核帖子")
    @PostMapping("/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> auditPost(@Valid @RequestBody PostAuditRequest request) {
        postService.auditPost(request);
        return Result.success("审核成功", null);
    }

    @Operation(summary = "获取热门帖子", description = "根据浏览量获取热门帖子")
    @GetMapping("/hot")
    public Result<List<PostResponse>> getHotPosts(
            @RequestParam(defaultValue = "10") int limit) {
        List<PostResponse> posts = postService.getHotPosts(limit);
        return Result.success(posts);
    }

    @Operation(summary = "获取推荐帖子", description = "获取精华和高赞帖子")
    @GetMapping("/recommend")
    public Result<List<PostResponse>> getRecommendPosts(
            @RequestParam(defaultValue = "10") int limit) {
        List<PostResponse> posts = postService.getRecommendPosts(limit);
        return Result.success(posts);
    }

    @Operation(summary = "置顶帖子", description = "管理员设置帖子置顶")
    @PostMapping("/{id}/top")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> topPost(
            @PathVariable Long id,
            @RequestParam Integer isTop) {
        postService.topPost(id, isTop);
        return Result.success("操作成功", null);
    }

    @Operation(summary = "设为精华", description = "管理员设置帖子为精华")
    @PostMapping("/{id}/essence")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> essencePost(
            @PathVariable Long id,
            @RequestParam Integer isEssence) {
        postService.essencePost(id, isEssence);
        return Result.success("操作成功", null);
    }
}
