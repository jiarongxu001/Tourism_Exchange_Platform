package com.shanhai.tourism.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.community.entity.Comment;
import com.shanhai.tourism.community.entity.Post;

/**
 * 景区负责人服务接口
 */
public interface ManagerService {

    // ==================== 我的景点管理 ====================

    /**
     * 获取我的景点列表
     */
    IPage<Attraction> getMyAttractions(Page<Attraction> page, Integer status);

    /**
     * 创建景点
     */
    void createAttraction(Attraction attraction);

    /**
     * 更新景点
     */
    void updateAttraction(Attraction attraction);

    /**
     * 删除景点
     */
    void deleteAttraction(Long attractionId);

    /**
     * 提交景点审核
     */
    void submitAttractionForAudit(Long attractionId);

    // ==================== 景点评论管理 ====================

    /**
     * 获取我的景点的评论列表
     */
    IPage<Comment> getMyAttractionComments(Page<Comment> page, Long attractionId, Integer status);

    /**
     * 删除评论
     */
    void deleteComment(Long commentId);

    /**
     * 回复评论
     */
    void replyComment(Long commentId, String content);

    // ==================== 话题活动发布 ====================

    /**
     * 发布话题活动
     */
    void publishTopic(Post post);

    /**
     * 获取我发布的话题列表
     */
    IPage<Post> getMyTopics(Page<Post> page);

    /**
     * 更新话题
     */
    void updateTopic(Post post);

    /**
     * 删除话题
     */
    void deleteTopic(Long topicId);
}
