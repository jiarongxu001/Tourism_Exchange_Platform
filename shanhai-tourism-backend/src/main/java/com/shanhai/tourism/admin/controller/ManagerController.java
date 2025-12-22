package com.shanhai.tourism.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.admin.service.ManagerService;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.common.result.Result;
import com.shanhai.tourism.community.entity.Comment;
import com.shanhai.tourism.community.entity.Post;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 景区负责人控制器
 */
@RestController
@RequestMapping("/api/manager")
@RequiredArgsConstructor
public class ManagerController {

    private final ManagerService managerService;

    // ==================== 我的景点管理 ====================

    /**
     * 获取我的景点列表
     */
    @GetMapping("/attractions")
    public Result<IPage<Attraction>> getMyAttractions(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {

        Page<Attraction> page = new Page<>(current, size);
        IPage<Attraction> result = managerService.getMyAttractions(page, status);
        return Result.success(result);
    }

    /**
     * 创建景点
     */
    @PostMapping("/attractions")
    public Result<Void> createAttraction(@RequestBody Attraction attraction) {
        managerService.createAttraction(attraction);
        return Result.success();
    }

    /**
     * 更新景点
     */
    @PutMapping("/attractions/{attractionId}")
    public Result<Void> updateAttraction(
            @PathVariable Long attractionId,
            @RequestBody Attraction attraction) {
        attraction.setId(attractionId);
        managerService.updateAttraction(attraction);
        return Result.success();
    }

    /**
     * 删除景点
     */
    @DeleteMapping("/attractions/{attractionId}")
    public Result<Void> deleteAttraction(@PathVariable Long attractionId) {
        managerService.deleteAttraction(attractionId);
        return Result.success();
    }

    /**
     * 提交景点审核
     */
    @PostMapping("/attractions/{attractionId}/submit")
    public Result<Void> submitAttractionForAudit(@PathVariable Long attractionId) {
        managerService.submitAttractionForAudit(attractionId);
        return Result.success();
    }

    // ==================== 景点评论管理 ====================

    /**
     * 获取景点评论列表
     */
    @GetMapping("/comments")
    public Result<IPage<Comment>> getMyAttractionComments(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long attractionId,
            @RequestParam(required = false) Integer status) {

        Page<Comment> page = new Page<>(current, size);
        IPage<Comment> result = managerService.getMyAttractionComments(page, attractionId, status);
        return Result.success(result);
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/comments/{commentId}")
    public Result<Void> deleteComment(@PathVariable Long commentId) {
        managerService.deleteComment(commentId);
        return Result.success();
    }

    /**
     * 回复评论
     */
    @PostMapping("/comments/{commentId}/reply")
    public Result<Void> replyComment(
            @PathVariable Long commentId,
            @RequestParam String content) {
        managerService.replyComment(commentId, content);
        return Result.success();
    }

    // ==================== 话题活动发布 ====================

    /**
     * 发布话题活动
     */
    @PostMapping("/topics")
    public Result<Void> publishTopic(@RequestBody Post post) {
        managerService.publishTopic(post);
        return Result.success();
    }

    /**
     * 获取我的话题列表
     */
    @GetMapping("/topics")
    public Result<IPage<Post>> getMyTopics(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {

        Page<Post> page = new Page<>(current, size);
        IPage<Post> result = managerService.getMyTopics(page);
        return Result.success(result);
    }

    /**
     * 更新话题
     */
    @PutMapping("/topics/{topicId}")
    public Result<Void> updateTopic(
            @PathVariable Long topicId,
            @RequestBody Post post) {
        post.setId(topicId);
        managerService.updateTopic(post);
        return Result.success();
    }

    /**
     * 删除话题
     */
    @DeleteMapping("/topics/{topicId}")
    public Result<Void> deleteTopic(@PathVariable Long topicId) {
        managerService.deleteTopic(topicId);
        return Result.success();
    }
}
