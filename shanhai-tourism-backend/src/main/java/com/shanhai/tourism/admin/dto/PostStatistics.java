package com.shanhai.tourism.admin.dto;

import lombok.Data;

/**
 * 帖子统计DTO
 */
@Data
public class PostStatistics {
    /**
     * 总帖子数
     */
    private Long totalPosts;

    /**
     * 待审核帖子数
     */
    private Long pendingPosts;

    /**
     * 已通过帖子数
     */
    private Long approvedPosts;

    /**
     * 已拒绝帖子数
     */
    private Long rejectedPosts;

    /**
     * 今日新增帖子数
     */
    private Long todayNewPosts;

    /**
     * 本月新增帖子数
     */
    private Long monthNewPosts;

    /**
     * 总评论数
     */
    private Long totalComments;

    /**
     * 总点赞数
     */
    private Long totalLikes;
}
