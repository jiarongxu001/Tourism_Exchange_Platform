package com.shanhai.tourism.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.community.dto.PostAuditRequest;
import com.shanhai.tourism.community.dto.PostQueryRequest;
import com.shanhai.tourism.community.dto.PostRequest;
import com.shanhai.tourism.community.dto.PostResponse;
import com.shanhai.tourism.community.entity.Post;

import java.util.List;

/**
 * 帖子服务接口
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
public interface PostService {

    /**
     * 创建帖子
     */
    Post createPost(PostRequest request);

    /**
     * 更新帖子
     */
    Post updatePost(PostRequest request);

    /**
     * 删除帖子
     */
    void deletePost(Long id);

    /**
     * 根据ID查询帖子详情
     */
    PostResponse getPostById(Long id);

    /**
     * 分页查询帖子列表
     */
    Page<PostResponse> pagePost(PostQueryRequest request);

    /**
     * 审核帖子
     */
    void auditPost(PostAuditRequest request);

    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long id);

    /**
     * 更新点赞数
     */
    void updateLikeCount(Long id, int delta);

    /**
     * 更新评论数
     */
    void updateCommentCount(Long id, int delta);

    /**
     * 更新收藏数
     */
    void updateCollectionCount(Long id, int delta);

    /**
     * 获取热门帖子
     */
    List<PostResponse> getHotPosts(int limit);

    /**
     * 获取推荐帖子
     */
    List<PostResponse> getRecommendPosts(int limit);

    /**
     * 置顶帖子
     */
    void topPost(Long id, Integer isTop);

    /**
     * 设为精华
     */
    void essencePost(Long id, Integer isEssence);
}
