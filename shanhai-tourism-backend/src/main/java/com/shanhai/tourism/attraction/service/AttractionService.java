package com.shanhai.tourism.attraction.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.attraction.dto.AttractionAuditRequest;
import com.shanhai.tourism.attraction.dto.AttractionQueryRequest;
import com.shanhai.tourism.attraction.dto.AttractionRequest;
import com.shanhai.tourism.attraction.dto.AttractionResponse;
import com.shanhai.tourism.attraction.entity.Attraction;

import java.util.List;

/**
 * 景点Service接口
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
public interface AttractionService {

    /**
     * 新增景点
     *
     * @param request 景点信息
     * @return 景点
     */
    Attraction createAttraction(AttractionRequest request);

    /**
     * 更新景点
     *
     * @param request 景点信息
     * @return 景点
     */
    Attraction updateAttraction(AttractionRequest request);

    /**
     * 删除景点
     *
     * @param attractionId 景点ID
     */
    void deleteAttraction(Long attractionId);

    /**
     * 根据ID查询景点
     *
     * @param attractionId 景点ID
     * @return 景点
     */
    AttractionResponse getAttractionById(Long attractionId);

    /**
     * 分页查询景点列表
     *
     * @param request 查询条件
     * @return 分页结果
     */
    Page<AttractionResponse> pageAttractions(AttractionQueryRequest request);

    /**
     * 审核景点
     *
     * @param request 审核请求
     */
    void auditAttraction(AttractionAuditRequest request);

    /**
     * 增加浏览次数
     *
     * @param attractionId 景点ID
     */
    void incrementViewCount(Long attractionId);

    /**
     * 获取热门景点
     *
     * @param limit 数量
     * @return 景点列表
     */
    List<AttractionResponse> getHotAttractions(int limit);

    /**
     * 获取推荐景点
     *
     * @param limit 数量
     * @return 景点列表
     */
    List<AttractionResponse> getRecommendAttractions(int limit);
}
