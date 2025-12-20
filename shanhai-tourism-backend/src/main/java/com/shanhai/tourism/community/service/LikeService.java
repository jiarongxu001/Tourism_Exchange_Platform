package com.shanhai.tourism.community.service;

/**
 * 点赞服务接口
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
public interface LikeService {

    /**
     * 点赞
     * @param targetType 目标类型：1-帖子，2-景点，3-评论
     * @param targetId 目标ID
     */
    void like(Integer targetType, Long targetId);

    /**
     * 取消点赞
     * @param targetType 目标类型：1-帖子，2-景点，3-评论
     * @param targetId 目标ID
     */
    void unlike(Integer targetType, Long targetId);

    /**
     * 检查是否已点赞
     * @param targetType 目标类型：1-帖子，2-景点，3-评论
     * @param targetId 目标ID
     * @return 是否已点赞
     */
    boolean isLiked(Integer targetType, Long targetId);
}
