package com.shanhai.tourism.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.attraction.mapper.AttractionMapper;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.auth.mapper.UserMapper;
import com.shanhai.tourism.collection.entity.BrowseHistory;
import com.shanhai.tourism.collection.entity.Collection;
import com.shanhai.tourism.collection.mapper.BrowseHistoryMapper;
import com.shanhai.tourism.collection.mapper.CollectionMapper;
import com.shanhai.tourism.common.exception.BusinessException;
import com.shanhai.tourism.common.result.ResultCode;
import com.shanhai.tourism.recommend.dto.RecommendResponse;
import com.shanhai.tourism.recommend.entity.UserPreference;
import com.shanhai.tourism.recommend.mapper.UserPreferenceMapper;
import com.shanhai.tourism.recommend.service.RecommendService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐Service实现类
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class RecommendServiceImpl implements RecommendService {

    private final AttractionMapper attractionMapper;
    private final UserMapper userMapper;
    private final BrowseHistoryMapper browseHistoryMapper;
    private final CollectionMapper collectionMapper;
    private final UserPreferenceMapper userPreferenceMapper;

    @Override
    public List<RecommendResponse> getPersonalizedRecommendations(int limit) {
        try {
            // 获取当前用户
            String username = getCurrentUsername();
            User user = getUserByUsername(username);

            // 更新用户偏好
            updateUserPreferences(user.getId());

            // 综合多种推荐算法
            Map<Long, RecommendResponse> recommendMap = new HashMap<>();

            // 1. 基于浏览历史的推荐（权重：30%）
            List<RecommendResponse> historyBased = getHistoryBasedRecommendations(limit * 2);
            addToRecommendMap(recommendMap, historyBased, 0.3, "基于浏览历史");

            // 2. 基于收藏的推荐（权重：25%）
            List<RecommendResponse> collectionBased = getCollectionBasedRecommendations(limit * 2);
            addToRecommendMap(recommendMap, collectionBased, 0.25, "基于收藏偏好");

            // 3. 协同过滤推荐（权重：25%）
            List<RecommendResponse> collaborative = getCollaborativeRecommendations(limit * 2);
            addToRecommendMap(recommendMap, collaborative, 0.25, "相似用户喜欢");

            // 4. 热门推荐（权重：20%）
            List<RecommendResponse> hot = getHotRecommendations(limit * 2);
            addToRecommendMap(recommendMap, hot, 0.2, "热门景点");

            // 按综合分数排序并返回
            return recommendMap.values().stream()
                    .sorted(Comparator.comparing(RecommendResponse::getRecommendScore).reversed())
                    .limit(limit)
                    .collect(Collectors.toList());

        } catch (BusinessException e) {
            // 未登录用户返回热门推荐
            return getHotRecommendations(limit);
        }
    }

    @Override
    public List<RecommendResponse> getHistoryBasedRecommendations(int limit) {
        try {
            // 获取当前用户
            String username = getCurrentUsername();
            User user = getUserByUsername(username);

            // 获取用户浏览历史（景点类型）
            LambdaQueryWrapper<BrowseHistory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(BrowseHistory::getUserId, user.getId())
                    .eq(BrowseHistory::getTargetType, 2) // 景点
                    .orderByDesc(BrowseHistory::getBrowseTime)
                    .last("LIMIT 20");

            List<BrowseHistory> histories = browseHistoryMapper.selectList(queryWrapper);
            if (histories.isEmpty()) {
                return new ArrayList<>();
            }

            // 获取浏览过的景点ID集合
            Set<Long> viewedAttractionIds = histories.stream()
                    .map(BrowseHistory::getTargetId)
                    .collect(Collectors.toSet());

            // 统计浏览过的景点分类
            Map<String, Long> categoryCount = new HashMap<>();
            for (BrowseHistory history : histories) {
                Attraction attraction = attractionMapper.selectById(history.getTargetId());
                if (attraction != null && StrUtil.isNotBlank(attraction.getCategory())) {
                    categoryCount.merge(attraction.getCategory(), 1L, Long::sum);
                }
            }

            // 找到用户最感兴趣的分类
            String topCategory = categoryCount.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);

            if (topCategory == null) {
                return new ArrayList<>();
            }

            // 推荐同类别的景点（排除已浏览的）
            LambdaQueryWrapper<Attraction> attractionQuery = new LambdaQueryWrapper<>();
            attractionQuery.eq(Attraction::getCategory, topCategory)
                    .eq(Attraction::getStatus, 1) // 上架状态
                    .notIn(Attraction::getId, viewedAttractionIds)
                    .orderByDesc(Attraction::getRating)
                    .orderByDesc(Attraction::getViewCount)
                    .last("LIMIT " + limit);

            List<Attraction> attractions = attractionMapper.selectList(attractionQuery);
            return attractions.stream()
                    .map(attraction -> buildRecommendResponse(attraction, "与您浏览过的" + topCategory + "景点相似"))
                    .collect(Collectors.toList());

        } catch (BusinessException e) {
            return new ArrayList<>();
        }
    }

    @Override
    public List<RecommendResponse> getCollectionBasedRecommendations(int limit) {
        try {
            // 获取当前用户
            String username = getCurrentUsername();
            User user = getUserByUsername(username);

            // 获取用户收藏（景点类型）
            LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Collection::getUserId, user.getId())
                    .eq(Collection::getTargetType, 2); // 景点

            List<Collection> collections = collectionMapper.selectList(queryWrapper);
            if (collections.isEmpty()) {
                return new ArrayList<>();
            }

            // 获取收藏的景点ID集合
            Set<Long> collectedAttractionIds = collections.stream()
                    .map(Collection::getTargetId)
                    .collect(Collectors.toSet());

            // 统计收藏的景点分类和等级
            Map<String, Long> categoryCount = new HashMap<>();
            Map<String, Long> levelCount = new HashMap<>();

            for (Collection collection : collections) {
                Attraction attraction = attractionMapper.selectById(collection.getTargetId());
                if (attraction != null) {
                    if (StrUtil.isNotBlank(attraction.getCategory())) {
                        categoryCount.merge(attraction.getCategory(), 1L, Long::sum);
                    }
                    if (StrUtil.isNotBlank(attraction.getLevel())) {
                        levelCount.merge(attraction.getLevel(), 1L, Long::sum);
                    }
                }
            }

            // 找到最喜欢的分类和等级
            String topCategory = categoryCount.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);

            String topLevel = levelCount.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);

            // 推荐同类别或同等级的景点
            LambdaQueryWrapper<Attraction> attractionQuery = new LambdaQueryWrapper<>();
            attractionQuery.eq(Attraction::getStatus, 1)
                    .notIn(Attraction::getId, collectedAttractionIds);

            if (topCategory != null) {
                attractionQuery.and(wrapper -> wrapper
                        .eq(Attraction::getCategory, topCategory)
                        .or()
                        .eq(topLevel != null, Attraction::getLevel, topLevel));
            }

            attractionQuery.orderByDesc(Attraction::getRating)
                    .orderByDesc(Attraction::getLikeCount)
                    .last("LIMIT " + limit);

            List<Attraction> attractions = attractionMapper.selectList(attractionQuery);
            String reason = topCategory != null ? "与您收藏的" + topCategory + "景点相似" : "根据您的收藏偏好";
            return attractions.stream()
                    .map(attraction -> buildRecommendResponse(attraction, reason))
                    .collect(Collectors.toList());

        } catch (BusinessException e) {
            return new ArrayList<>();
        }
    }

    @Override
    public List<RecommendResponse> getHotRecommendations(int limit) {
        // 获取当前季节
        int month = LocalDateTime.now().getMonthValue();
        String season = getSeason(month);

        // 热门景点推荐（基于浏览量、评分、点赞数）
        LambdaQueryWrapper<Attraction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attraction::getStatus, 1)
                .orderByDesc(Attraction::getViewCount)
                .orderByDesc(Attraction::getRating)
                .orderByDesc(Attraction::getLikeCount)
                .last("LIMIT " + limit);

        List<Attraction> attractions = attractionMapper.selectList(queryWrapper);
        return attractions.stream()
                .map(attraction -> buildRecommendResponse(attraction, season + "热门景点"))
                .collect(Collectors.toList());
    }

    @Override
    public List<RecommendResponse> getCollaborativeRecommendations(int limit) {
        try {
            // 获取当前用户
            String username = getCurrentUsername();
            User user = getUserByUsername(username);

            // 获取当前用户收藏的景点
            LambdaQueryWrapper<Collection> userCollectionQuery = new LambdaQueryWrapper<>();
            userCollectionQuery.eq(Collection::getUserId, user.getId())
                    .eq(Collection::getTargetType, 2);
            List<Collection> userCollections = collectionMapper.selectList(userCollectionQuery);

            if (userCollections.isEmpty()) {
                return new ArrayList<>();
            }

            Set<Long> userAttractionIds = userCollections.stream()
                    .map(Collection::getTargetId)
                    .collect(Collectors.toSet());

            // 找到有相似收藏的用户（协同过滤）
            Map<Long, Integer> similarUserScores = new HashMap<>();

            for (Long attractionId : userAttractionIds) {
                LambdaQueryWrapper<Collection> similarQuery = new LambdaQueryWrapper<>();
                similarQuery.eq(Collection::getTargetType, 2)
                        .eq(Collection::getTargetId, attractionId)
                        .ne(Collection::getUserId, user.getId());

                List<Collection> similarCollections = collectionMapper.selectList(similarQuery);
                for (Collection collection : similarCollections) {
                    similarUserScores.merge(collection.getUserId(), 1, Integer::sum);
                }
            }

            // 找到最相似的用户（收藏交集最多的）
            List<Long> similarUserIds = similarUserScores.entrySet().stream()
                    .filter(entry -> entry.getValue() >= 2) // 至少有2个共同收藏
                    .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                    .limit(10)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            if (similarUserIds.isEmpty()) {
                return new ArrayList<>();
            }

            // 获取相似用户收藏的景点（排除当前用户已收藏的）
            LambdaQueryWrapper<Collection> recommendQuery = new LambdaQueryWrapper<>();
            recommendQuery.eq(Collection::getTargetType, 2)
                    .in(Collection::getUserId, similarUserIds)
                    .notIn(Collection::getTargetId, userAttractionIds)
                    .groupBy(Collection::getTargetId)
                    .orderByDesc(Collection::getTargetId) // 按收藏次数排序的简化版
                    .last("LIMIT " + limit);

            List<Collection> recommendations = collectionMapper.selectList(recommendQuery);
            Set<Long> recommendAttractionIds = recommendations.stream()
                    .map(Collection::getTargetId)
                    .collect(Collectors.toSet());

            if (recommendAttractionIds.isEmpty()) {
                return new ArrayList<>();
            }

            // 查询推荐的景点详情
            LambdaQueryWrapper<Attraction> attractionQuery = new LambdaQueryWrapper<>();
            attractionQuery.eq(Attraction::getStatus, 1)
                    .in(Attraction::getId, recommendAttractionIds);

            List<Attraction> attractions = attractionMapper.selectList(attractionQuery);
            return attractions.stream()
                    .map(attraction -> buildRecommendResponse(attraction, "与您兴趣相似的用户也喜欢"))
                    .collect(Collectors.toList());

        } catch (BusinessException e) {
            return new ArrayList<>();
        }
    }

    @Override
    public List<RecommendResponse> getSimilarAttractions(Long attractionId, int limit) {
        // 获取当前景点
        Attraction currentAttraction = attractionMapper.selectById(attractionId);
        if (currentAttraction == null) {
            return new ArrayList<>();
        }

        // 基于内容的相似推荐
        LambdaQueryWrapper<Attraction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attraction::getStatus, 1)
                .ne(Attraction::getId, attractionId);

        // 相同分类优先
        if (StrUtil.isNotBlank(currentAttraction.getCategory())) {
            queryWrapper.and(wrapper -> wrapper
                    .eq(Attraction::getCategory, currentAttraction.getCategory())
                    .or()
                    .eq(StrUtil.isNotBlank(currentAttraction.getLevel()),
                            Attraction::getLevel, currentAttraction.getLevel()));
        }

        // 相同地区次之
        if (StrUtil.isNotBlank(currentAttraction.getProvince())) {
            queryWrapper.or(wrapper -> wrapper
                    .eq(Attraction::getProvince, currentAttraction.getProvince()));
        }

        queryWrapper.orderByDesc(Attraction::getRating)
                .orderByDesc(Attraction::getViewCount)
                .last("LIMIT " + limit);

        List<Attraction> attractions = attractionMapper.selectList(queryWrapper);
        return attractions.stream()
                .map(attraction -> {
                    String reason = "与" + currentAttraction.getName() + "相似";
                    if (attraction.getCategory().equals(currentAttraction.getCategory())) {
                        reason = "同属" + currentAttraction.getCategory() + "景点";
                    }
                    return buildRecommendResponse(attraction, reason);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserPreferences(Long userId) {
        // 获取用户浏览历史
        LambdaQueryWrapper<BrowseHistory> historyQuery = new LambdaQueryWrapper<>();
        historyQuery.eq(BrowseHistory::getUserId, userId)
                .eq(BrowseHistory::getTargetType, 2)
                .orderByDesc(BrowseHistory::getBrowseTime)
                .last("LIMIT 50");

        List<BrowseHistory> histories = browseHistoryMapper.selectList(historyQuery);

        // 获取用户收藏
        LambdaQueryWrapper<Collection> collectionQuery = new LambdaQueryWrapper<>();
        collectionQuery.eq(Collection::getUserId, userId)
                .eq(Collection::getTargetType, 2);
        List<Collection> collections = collectionMapper.selectList(collectionQuery);

        // 统计分类偏好
        Map<String, Double> categoryScores = new HashMap<>();

        // 浏览历史权重：1分
        for (BrowseHistory history : histories) {
            Attraction attraction = attractionMapper.selectById(history.getTargetId());
            if (attraction != null && StrUtil.isNotBlank(attraction.getCategory())) {
                categoryScores.merge(attraction.getCategory(), 1.0, Double::sum);
            }
        }

        // 收藏权重：3分
        for (Collection collection : collections) {
            Attraction attraction = attractionMapper.selectById(collection.getTargetId());
            if (attraction != null && StrUtil.isNotBlank(attraction.getCategory())) {
                categoryScores.merge(attraction.getCategory(), 3.0, Double::sum);
            }
        }

        // 更新用户偏好
        for (Map.Entry<String, Double> entry : categoryScores.entrySet()) {
            LambdaQueryWrapper<UserPreference> preferenceQuery = new LambdaQueryWrapper<>();
            preferenceQuery.eq(UserPreference::getUserId, userId)
                    .eq(UserPreference::getCategory, entry.getKey());

            UserPreference preference = userPreferenceMapper.selectOne(preferenceQuery);
            if (preference == null) {
                preference = new UserPreference();
                preference.setUserId(userId);
                preference.setCategory(entry.getKey());
                preference.setScore(BigDecimal.valueOf(entry.getValue())
                        .setScale(2, RoundingMode.HALF_UP));
                userPreferenceMapper.insert(preference);
            } else {
                preference.setScore(BigDecimal.valueOf(entry.getValue())
                        .setScale(2, RoundingMode.HALF_UP));
                userPreferenceMapper.updateById(preference);
            }
        }
    }

    /**
     * 将推荐结果添加到综合推荐Map中
     */
    private void addToRecommendMap(Map<Long, RecommendResponse> map,
                                    List<RecommendResponse> recommendations,
                                    double weight,
                                    String reason) {
        for (int i = 0; i < recommendations.size(); i++) {
            RecommendResponse rec = recommendations.get(i);
            // 计算分数（位置越靠前分数越高）
            double score = (recommendations.size() - i) * weight;

            if (map.containsKey(rec.getId())) {
                // 已存在，累加分数
                RecommendResponse existing = map.get(rec.getId());
                BigDecimal newScore = existing.getRecommendScore()
                        .add(BigDecimal.valueOf(score));
                existing.setRecommendScore(newScore);
                // 合并推荐理由
                if (!existing.getReason().contains(reason)) {
                    existing.setReason(existing.getReason() + "、" + reason);
                }
            } else {
                // 新增
                rec.setRecommendScore(BigDecimal.valueOf(score)
                        .setScale(2, RoundingMode.HALF_UP));
                rec.setReason(reason);
                map.put(rec.getId(), rec);
            }
        }
    }

    /**
     * 构建推荐响应对象
     */
    private RecommendResponse buildRecommendResponse(Attraction attraction, String reason) {
        RecommendResponse response = new RecommendResponse();
        BeanUtil.copyProperties(attraction, response);
        response.setLocation(attraction.getProvince() + " " + attraction.getCity());
        response.setReason(reason);
        response.setRecommendScore(BigDecimal.ZERO);
        return response;
    }

    /**
     * 根据月份获取季节
     */
    private String getSeason(int month) {
        if (month >= 3 && month <= 5) return "春季";
        if (month >= 6 && month <= 8) return "夏季";
        if (month >= 9 && month <= 11) return "秋季";
        return "冬季";
    }

    /**
     * 获取当前登录用户名
     */
    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return authentication.getName();
    }

    /**
     * 根据用户名查询用户
     */
    private User getUserByUsername(String username) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(queryWrapper);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return user;
    }
}
