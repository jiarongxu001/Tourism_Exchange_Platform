package com.shanhai.tourism.recommend.service;

import com.shanhai.tourism.recommend.dto.RecommendResponse;

import java.util.List;

/**
 * 推荐服务接口
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
public interface RecommendService {

    /**
     * 获取个性化推荐景点
     * 综合多种推荐算法结果
     */
    List<RecommendResponse> getPersonalizedRecommendations(int limit);

    /**
     * 基于浏览历史的推荐
     */
    List<RecommendResponse> getHistoryBasedRecommendations(int limit);

    /**
     * 基于收藏的推荐
     */
    List<RecommendResponse> getCollectionBasedRecommendations(int limit);

    /**
     * 热门景点推荐
     */
    List<RecommendResponse> getHotRecommendations(int limit);

    /**
     * 协同过滤推荐（相似用户喜欢的内容）
     */
    List<RecommendResponse> getCollaborativeRecommendations(int limit);

    /**
     * 相似景点推荐（内容相似）
     */
    List<RecommendResponse> getSimilarAttractions(Long attractionId, int limit);

    /**
     * 更新用户偏好
     */
    void updateUserPreferences(Long userId);
}
