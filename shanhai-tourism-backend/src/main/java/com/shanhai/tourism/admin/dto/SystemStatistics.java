package com.shanhai.tourism.admin.dto;

import lombok.Data;

/**
 * 系统统计DTO
 */
@Data
public class SystemStatistics {
    /**
     * 用户统计
     */
    private UserStatistics userStatistics;

    /**
     * 景点统计
     */
    private AttractionStatistics attractionStatistics;

    /**
     * 帖子统计
     */
    private PostStatistics postStatistics;

    /**
     * 今日访问量
     */
    private Long todayVisits;

    /**
     * 总访问量
     */
    private Long totalVisits;

    /**
     * 今日活跃用户数
     */
    private Long todayActiveUsers;
}
