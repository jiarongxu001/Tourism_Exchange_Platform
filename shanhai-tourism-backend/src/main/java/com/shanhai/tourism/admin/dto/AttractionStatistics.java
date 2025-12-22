package com.shanhai.tourism.admin.dto;

import lombok.Data;

/**
 * 景点统计DTO
 */
@Data
public class AttractionStatistics {
    /**
     * 总景点数
     */
    private Long totalAttractions;

    /**
     * 待审核景点数
     */
    private Long pendingAttractions;

    /**
     * 已通过景点数
     */
    private Long approvedAttractions;

    /**
     * 已拒绝景点数
     */
    private Long rejectedAttractions;

    /**
     * 今日新增景点数
     */
    private Long todayNewAttractions;

    /**
     * 本月新增景点数
     */
    private Long monthNewAttractions;

    /**
     * 总浏览量
     */
    private Long totalViews;

    /**
     * 总收藏量
     */
    private Long totalCollections;
}
