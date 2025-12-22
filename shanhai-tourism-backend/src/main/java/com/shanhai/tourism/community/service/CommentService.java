package com.shanhai.tourism.community.service;

import com.shanhai.tourism.community.dto.CommentRequest;
import com.shanhai.tourism.community.dto.CommentResponse;
import com.shanhai.tourism.community.entity.Comment;

import java.util.List;

/**
 * 评论服务接口
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
public interface CommentService {

    /**
     * 添加评论
     */
    Comment addComment(CommentRequest request);

    /**
     * 删除评论
     */
    void deleteComment(Long id);

    /**
     * 获取评论列表（树形结构）
     */
    List<CommentResponse> getCommentTree(Integer targetType, Long targetId);

    /**
     * 获取评论列表（平铺结构）
     */
    List<CommentResponse> getCommentList(Integer targetType, Long targetId);

    /**
     * 更新点赞数
     */
    void updateLikeCount(Long id, int delta);
}
