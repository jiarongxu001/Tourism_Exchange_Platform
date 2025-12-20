package com.shanhai.tourism.attraction.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.attraction.dto.AttractionAuditRequest;
import com.shanhai.tourism.attraction.dto.AttractionQueryRequest;
import com.shanhai.tourism.attraction.dto.AttractionRequest;
import com.shanhai.tourism.attraction.dto.AttractionResponse;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.attraction.service.AttractionService;
import com.shanhai.tourism.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 景点控制器
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Tag(name = "景点管理", description = "景点相关接口")
@RestController
@RequestMapping("/api/attractions")
@RequiredArgsConstructor
public class AttractionController {

    private final AttractionService attractionService;

    @Operation(summary = "新增景点", description = "景区负责人或管理员可以新增景点")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Result<Attraction> createAttraction(@Valid @RequestBody AttractionRequest request) {
        Attraction attraction = attractionService.createAttraction(request);
        return Result.success("新增景点成功", attraction);
    }

    @Operation(summary = "更新景点", description = "更新景点信息")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Result<Attraction> updateAttraction(
            @PathVariable Long id,
            @Valid @RequestBody AttractionRequest request) {
        request.setId(id);
        Attraction attraction = attractionService.updateAttraction(request);
        return Result.success("更新景点成功", attraction);
    }

    @Operation(summary = "删除景点", description = "删除景点")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Result<Void> deleteAttraction(@PathVariable Long id) {
        attractionService.deleteAttraction(id);
        return Result.success("删除景点成功", null);
    }

    @Operation(summary = "查询景点详情", description = "根据ID查询景点详情")
    @GetMapping("/{id}")
    public Result<AttractionResponse> getAttractionById(@PathVariable Long id) {
        // 增加浏览次数
        attractionService.incrementViewCount(id);

        AttractionResponse attraction = attractionService.getAttractionById(id);
        return Result.success(attraction);
    }

    @Operation(summary = "分页查询景点列表", description = "支持多条件筛选和排序")
    @GetMapping
    public Result<Page<AttractionResponse>> pageAttractions(AttractionQueryRequest request) {
        Page<AttractionResponse> page = attractionService.pageAttractions(request);
        return Result.success(page);
    }

    @Operation(summary = "审核景点", description = "管理员审核景点")
    @PostMapping("/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> auditAttraction(@Valid @RequestBody AttractionAuditRequest request) {
        attractionService.auditAttraction(request);
        return Result.success("审核成功", null);
    }

    @Operation(summary = "获取热门景点", description = "根据浏览量获取热门景点")
    @GetMapping("/hot")
    public Result<List<AttractionResponse>> getHotAttractions(
            @RequestParam(defaultValue = "10") int limit) {
        List<AttractionResponse> attractions = attractionService.getHotAttractions(limit);
        return Result.success(attractions);
    }

    @Operation(summary = "获取推荐景点", description = "根据评分和浏览量获取推荐景点")
    @GetMapping("/recommend")
    public Result<List<AttractionResponse>> getRecommendAttractions(
            @RequestParam(defaultValue = "10") int limit) {
        List<AttractionResponse> attractions = attractionService.getRecommendAttractions(limit);
        return Result.success(attractions);
    }
}
