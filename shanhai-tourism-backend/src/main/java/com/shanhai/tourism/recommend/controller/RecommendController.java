package com.shanhai.tourism.recommend.controller;

import com.shanhai.tourism.common.result.Result;
import com.shanhai.tourism.recommend.dto.RecommendResponse;
import com.shanhai.tourism.recommend.service.RecommendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 推荐控制器
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Tag(name = "推荐管理", description = "个性化推荐相关接口")
@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    @Operation(summary = "获取个性化推荐", description = "综合多种算法的个性化推荐")
    @GetMapping("/personalized")
    public Result<List<RecommendResponse>> getPersonalizedRecommendations(
            @RequestParam(defaultValue = "10") int limit) {
        List<RecommendResponse> recommendations = recommendService.getPersonalizedRecommendations(limit);
        return Result.success(recommendations);
    }

    @Operation(summary = "基于浏览历史推荐", description = "根据用户浏览历史推荐相似景点")
    @GetMapping("/history-based")
    public Result<List<RecommendResponse>> getHistoryBasedRecommendations(
            @RequestParam(defaultValue = "10") int limit) {
        List<RecommendResponse> recommendations = recommendService.getHistoryBasedRecommendations(limit);
        return Result.success(recommendations);
    }

    @Operation(summary = "基于收藏推荐", description = "根据用户收藏推荐相似景点")
    @GetMapping("/collection-based")
    public Result<List<RecommendResponse>> getCollectionBasedRecommendations(
            @RequestParam(defaultValue = "10") int limit) {
        List<RecommendResponse> recommendations = recommendService.getCollectionBasedRecommendations(limit);
        return Result.success(recommendations);
    }

    @Operation(summary = "热门推荐", description = "根据季节和评分推荐热门景点")
    @GetMapping("/hot")
    public Result<List<RecommendResponse>> getHotRecommendations(
            @RequestParam(defaultValue = "10") int limit) {
        List<RecommendResponse> recommendations = recommendService.getHotRecommendations(limit);
        return Result.success(recommendations);
    }

    @Operation(summary = "协同过滤推荐", description = "根据相似用户喜好推荐")
    @GetMapping("/collaborative")
    public Result<List<RecommendResponse>> getCollaborativeRecommendations(
            @RequestParam(defaultValue = "10") int limit) {
        List<RecommendResponse> recommendations = recommendService.getCollaborativeRecommendations(limit);
        return Result.success(recommendations);
    }

    @Operation(summary = "相似景点推荐", description = "推荐与指定景点相似的其他景点")
    @GetMapping("/similar/{attractionId}")
    public Result<List<RecommendResponse>> getSimilarAttractions(
            @PathVariable Long attractionId,
            @RequestParam(defaultValue = "6") int limit) {
        List<RecommendResponse> recommendations = recommendService.getSimilarAttractions(attractionId, limit);
        return Result.success(recommendations);
    }
}
