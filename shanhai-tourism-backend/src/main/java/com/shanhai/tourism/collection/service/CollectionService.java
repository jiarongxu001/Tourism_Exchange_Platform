package com.shanhai.tourism.collection.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.collection.dto.CollectionRequest;
import com.shanhai.tourism.collection.dto.CollectionResponse;

import java.util.List;

/**
 * 收藏服务接口
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
public interface CollectionService {

    /**
     * 添加收藏
     */
    void addCollection(CollectionRequest request);

    /**
     * 取消收藏
     */
    void removeCollection(Integer targetType, Long targetId);

    /**
     * 检查是否已收藏
     */
    boolean isCollected(Integer targetType, Long targetId);

    /**
     * 获取用户收藏列表（分页）
     */
    Page<CollectionResponse> getUserCollections(Integer targetType, Integer pageNum, Integer pageSize);

    /**
     * 获取用户收藏列表（不分页）
     */
    List<CollectionResponse> getUserCollectionList(Integer targetType);

    /**
     * 获取收藏夹列表
     */
    List<String> getFolders();
}
