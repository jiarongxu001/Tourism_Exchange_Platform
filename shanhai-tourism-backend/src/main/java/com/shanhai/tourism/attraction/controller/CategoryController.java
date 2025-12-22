package com.shanhai.tourism.attraction.controller;

import com.shanhai.tourism.common.constant.AttractionConstants;
import com.shanhai.tourism.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分类控制器
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Tag(name = "景点分类", description = "景点分类相关接口")
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Operation(summary = "获取景点分类列表", description = "获取所有可用的景点分类")
    @GetMapping
    public Result<List<String>> getCategories() {
        return Result.success(AttractionConstants.CATEGORIES);
    }

    @Operation(summary = "获取景点等级列表", description = "获取所有可用的景点等级")
    @GetMapping("/levels")
    public Result<List<String>> getLevels() {
        return Result.success(AttractionConstants.LEVELS);
    }

    @Operation(summary = "获取热门标签列表", description = "获取所有热门标签")
    @GetMapping("/tags")
    public Result<List<String>> getTags() {
        return Result.success(AttractionConstants.POPULAR_TAGS);
    }

    @Operation(summary = "获取省份列表", description = "获取所有省份")
    @GetMapping("/provinces")
    public Result<List<String>> getProvinces() {
        return Result.success(AttractionConstants.PROVINCES);
    }

    @Operation(summary = "获取所有字典数据", description = "获取所有分类、等级、标签、省份数据")
    @GetMapping("/all")
    public Result<Map<String, List<String>>> getAllDictionaries() {
        Map<String, List<String>> result = new HashMap<>();
        result.put("categories", AttractionConstants.CATEGORIES);
        result.put("levels", AttractionConstants.LEVELS);
        result.put("tags", AttractionConstants.POPULAR_TAGS);
        result.put("provinces", AttractionConstants.PROVINCES);
        return Result.success(result);
    }
}
