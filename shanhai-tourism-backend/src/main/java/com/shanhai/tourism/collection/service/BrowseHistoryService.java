package com.shanhai.tourism.collection.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.collection.dto.BrowseHistoryResponse;

import java.util.List;

/**
 * 浏览历史服务接口
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
public interface BrowseHistoryService {

    /**
     * 添加浏览历史
     */
    void addBrowseHistory(Integer targetType, Long targetId);

    /**
     * 获取用户浏览历史（分页）
     */
    Page<BrowseHistoryResponse> getUserBrowseHistory(Integer targetType, Integer pageNum, Integer pageSize);

    /**
     * 获取用户浏览历史（不分页）
     */
    List<BrowseHistoryResponse> getUserBrowseHistoryList(Integer targetType);

    /**
     * 清除浏览历史
     */
    void clearHistory(Integer targetType);

    /**
     * 删除单条浏览历史
     */
    void deleteHistory(Long id);
}
