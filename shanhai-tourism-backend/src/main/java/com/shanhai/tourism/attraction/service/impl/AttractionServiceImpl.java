package com.shanhai.tourism.attraction.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.attraction.dto.AttractionAuditRequest;
import com.shanhai.tourism.attraction.dto.AttractionQueryRequest;
import com.shanhai.tourism.attraction.dto.AttractionRequest;
import com.shanhai.tourism.attraction.dto.AttractionResponse;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.attraction.mapper.AttractionMapper;
import com.shanhai.tourism.attraction.service.AttractionService;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.auth.mapper.UserMapper;
import com.shanhai.tourism.common.exception.BusinessException;
import com.shanhai.tourism.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 景点Service实现类
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class AttractionServiceImpl implements AttractionService {

    private final AttractionMapper attractionMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Attraction createAttraction(AttractionRequest request) {
        // 检查景点名称是否已存在
        LambdaQueryWrapper<Attraction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attraction::getName, request.getName());
        if (attractionMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "景点名称已存在");
        }

        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 创建景点
        Attraction attraction = new Attraction();
        BeanUtil.copyProperties(request, attraction);

        // 设置管理员ID
        attraction.setManagerId(user.getId());

        // 初始化统计数据
        attraction.setViewCount(0);
        attraction.setLikeCount(0);
        attraction.setCollectionCount(0);
        attraction.setCommentCount(0);
        attraction.setRating(BigDecimal.ZERO);

        // 根据角色设置状态（管理员发布直接上架，景区负责人发布需审核）
        if (user.getRoleId() == 1) {
            attraction.setStatus(1); // 管理员发布直接上架
        } else {
            attraction.setStatus(2); // 景区负责人发布待审核
        }

        attractionMapper.insert(attraction);
        return attraction;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Attraction updateAttraction(AttractionRequest request) {
        if (request.getId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "景点ID不能为空");
        }

        // 查询景点
        Attraction attraction = attractionMapper.selectById(request.getId());
        if (attraction == null) {
            throw new BusinessException(ResultCode.ATTRACTION_NOT_FOUND);
        }

        // 权限检查（只有管理员或景点负责人本人可以编辑）
        String username = getCurrentUsername();
        User user = getUserByUsername(username);
        if (user.getRoleId() != 1 && !attraction.getManagerId().equals(user.getId())) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }

        // 更新景点信息
        BeanUtil.copyProperties(request, attraction, "id", "viewCount", "likeCount",
                "collectionCount", "commentCount", "rating", "managerId", "createTime");

        // 景区负责人修改后需要重新审核
        if (user.getRoleId() != 1) {
            attraction.setStatus(2); // 待审核
        }

        attractionMapper.updateById(attraction);
        return attraction;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAttraction(Long attractionId) {
        // 查询景点
        Attraction attraction = attractionMapper.selectById(attractionId);
        if (attraction == null) {
            throw new BusinessException(ResultCode.ATTRACTION_NOT_FOUND);
        }

        // 权限检查
        String username = getCurrentUsername();
        User user = getUserByUsername(username);
        if (user.getRoleId() != 1 && !attraction.getManagerId().equals(user.getId())) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }

        // 逻辑删除
        attractionMapper.deleteById(attractionId);
    }

    @Override
    public AttractionResponse getAttractionById(Long attractionId) {
        Attraction attraction = attractionMapper.selectById(attractionId);
        if (attraction == null) {
            throw new BusinessException(ResultCode.ATTRACTION_NOT_FOUND);
        }

        return buildAttractionResponse(attraction);
    }

    @Override
    public Page<AttractionResponse> pageAttractions(AttractionQueryRequest request) {
        // 构建查询条件
        LambdaQueryWrapper<Attraction> queryWrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (StrUtil.isNotBlank(request.getKeyword())) {
            queryWrapper.like(Attraction::getName, request.getKeyword())
                    .or()
                    .like(Attraction::getDescription, request.getKeyword());
        }

        // 地区筛选
        queryWrapper.eq(StrUtil.isNotBlank(request.getProvince()), Attraction::getProvince, request.getProvince())
                .eq(StrUtil.isNotBlank(request.getCity()), Attraction::getCity, request.getCity());

        // 分类筛选
        queryWrapper.eq(StrUtil.isNotBlank(request.getCategory()), Attraction::getCategory, request.getCategory());

        // 等级筛选
        queryWrapper.eq(StrUtil.isNotBlank(request.getLevel()), Attraction::getLevel, request.getLevel());

        // 标签筛选
        if (StrUtil.isNotBlank(request.getTag())) {
            queryWrapper.like(Attraction::getTags, request.getTag());
        }

        // 状态筛选
        queryWrapper.eq(request.getStatus() != null, Attraction::getStatus, request.getStatus());

        // 排序
        String orderBy = request.getOrderBy();
        boolean isAsc = "asc".equalsIgnoreCase(request.getOrder());

        switch (orderBy) {
            case "viewCount":
                queryWrapper.orderBy(true, isAsc, Attraction::getViewCount);
                break;
            case "rating":
                queryWrapper.orderBy(true, isAsc, Attraction::getRating);
                break;
            default:
                queryWrapper.orderBy(true, isAsc, Attraction::getCreateTime);
                break;
        }

        // 分页查询
        Page<Attraction> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Attraction> attractionPage = attractionMapper.selectPage(page, queryWrapper);

        // 转换为响应对象
        Page<AttractionResponse> responsePage = new Page<>();
        BeanUtil.copyProperties(attractionPage, responsePage, "records");

        List<AttractionResponse> responseList = attractionPage.getRecords().stream()
                .map(this::buildAttractionResponse)
                .collect(Collectors.toList());
        responsePage.setRecords(responseList);

        return responsePage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditAttraction(AttractionAuditRequest request) {
        // 查询景点
        Attraction attraction = attractionMapper.selectById(request.getAttractionId());
        if (attraction == null) {
            throw new BusinessException(ResultCode.ATTRACTION_NOT_FOUND);
        }

        // 检查是否是待审核状态
        if (attraction.getStatus() != 2) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "该景点不是待审核状态");
        }

        // 更新状态
        LambdaUpdateWrapper<Attraction> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Attraction::getId, request.getAttractionId())
                .set(Attraction::getStatus, request.getStatus());

        attractionMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long attractionId) {
        LambdaUpdateWrapper<Attraction> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Attraction::getId, attractionId)
                .setSql("view_count = view_count + 1");
        attractionMapper.update(null, updateWrapper);
    }

    @Override
    public List<AttractionResponse> getHotAttractions(int limit) {
        LambdaQueryWrapper<Attraction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attraction::getStatus, 1) // 只查询上架的景点
                .orderByDesc(Attraction::getViewCount)
                .last("LIMIT " + limit);

        List<Attraction> attractions = attractionMapper.selectList(queryWrapper);
        return attractions.stream()
                .map(this::buildAttractionResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AttractionResponse> getRecommendAttractions(int limit) {
        LambdaQueryWrapper<Attraction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attraction::getStatus, 1) // 只查询上架的景点
                .orderByDesc(Attraction::getRating)
                .orderByDesc(Attraction::getViewCount)
                .last("LIMIT " + limit);

        List<Attraction> attractions = attractionMapper.selectList(queryWrapper);
        return attractions.stream()
                .map(this::buildAttractionResponse)
                .collect(Collectors.toList());
    }

    /**
     * 构建景点响应对象
     */
    private AttractionResponse buildAttractionResponse(Attraction attraction) {
        AttractionResponse response = new AttractionResponse();
        BeanUtil.copyProperties(attraction, response);

        // 查询负责人信息
        if (attraction.getManagerId() != null) {
            User manager = userMapper.selectById(attraction.getManagerId());
            if (manager != null) {
                response.setManagerName(manager.getNickname() != null ? manager.getNickname() : manager.getUsername());
            }
        }

        return response;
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
