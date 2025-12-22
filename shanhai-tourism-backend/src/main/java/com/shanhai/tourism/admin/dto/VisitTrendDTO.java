package com.shanhai.tourism.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 访问趋势DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VisitTrendDTO {
    /**
     * 日期
     */
    private String date;

    /**
     * 访问量
     */
    private Long visits;

    /**
     * 新增用户数
     */
    private Long newUsers;

    /**
     * 活跃用户数
     */
    private Long activeUsers;
}
