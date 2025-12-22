package com.shanhai.tourism.admin.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户统计DTO
 */
@Data
public class UserStatistics {
    /**
     * 总用户数
     */
    private Long totalUsers;

    /**
     * 今日新增用户数
     */
    private Long todayNewUsers;

    /**
     * 本月新增用户数
     */
    private Long monthNewUsers;

    /**
     * 活跃用户数（近7天有操作）
     */
    private Long activeUsers;

    /**
     * 普通用户数
     */
    private Long normalUsers;

    /**
     * 景区负责人数
     */
    private Long managerUsers;

    /**
     * 管理员数
     */
    private Long adminUsers;

    /**
     * 禁用用户数
     */
    private Long bannedUsers;

    /**
     * 用户增长率（与上月相比）
     */
    private BigDecimal growthRate;
}
