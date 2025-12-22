package com.shanhai.tourism.collection.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.attraction.mapper.AttractionMapper;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.auth.mapper.UserMapper;
import com.shanhai.tourism.collection.dto.BrowseHistoryResponse;
import com.shanhai.tourism.collection.entity.BrowseHistory;
import com.shanhai.tourism.collection.mapper.BrowseHistoryMapper;
import com.shanhai.tourism.collection.service.BrowseHistoryService;
import com.shanhai.tourism.community.entity.Post;
import com.shanhai.tourism.community.mapper.PostMapper;
import com.shanhai.tourism.common.exception.BusinessException;
import com.shanhai.tourism.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 浏览历史Service实现类
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class BrowseHistoryServiceImpl implements BrowseHistoryService {

    private final BrowseHistoryMapper browseHistoryMapper;
    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final AttractionMapper attractionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addBrowseHistory(Integer targetType, Long targetId) {
        try {
            // 获取当前用户（可能未登录）
            String username = getCurrentUsername();
            User user = getUserByUsername(username);

            // 创建浏览历史记录
            BrowseHistory history = new BrowseHistory();
            history.setUserId(user.getId());
            history.setTargetType(targetType);
            history.setTargetId(targetId);
            history.setBrowseTime(LocalDateTime.now());
            history.setDuration(0);

            browseHistoryMapper.insert(history);
        } catch (BusinessException e) {
            // 未登录时不记录浏览历史
        }
    }

    @Override
    public Page<BrowseHistoryResponse> getUserBrowseHistory(Integer targetType, Integer pageNum, Integer pageSize) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 构建查询条件
        LambdaQueryWrapper<BrowseHistory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BrowseHistory::getUserId, user.getId())
                .eq(targetType != null, BrowseHistory::getTargetType, targetType)
                .orderByDesc(BrowseHistory::getBrowseTime);

        // 分页查询
        Page<BrowseHistory> page = new Page<>(pageNum, pageSize);
        Page<BrowseHistory> historyPage = browseHistoryMapper.selectPage(page, queryWrapper);

        // 转换为响应对象
        Page<BrowseHistoryResponse> responsePage = new Page<>();
        BeanUtil.copyProperties(historyPage, responsePage, "records");

        List<BrowseHistoryResponse> responseList = historyPage.getRecords().stream()
                .map(this::buildBrowseHistoryResponse)
                .collect(Collectors.toList());
        responsePage.setRecords(responseList);

        return responsePage;
    }

    @Override
    public List<BrowseHistoryResponse> getUserBrowseHistoryList(Integer targetType) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 构建查询条件
        LambdaQueryWrapper<BrowseHistory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BrowseHistory::getUserId, user.getId())
                .eq(targetType != null, BrowseHistory::getTargetType, targetType)
                .orderByDesc(BrowseHistory::getBrowseTime);

        List<BrowseHistory> histories = browseHistoryMapper.selectList(queryWrapper);

        return histories.stream()
                .map(this::buildBrowseHistoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearHistory(Integer targetType) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 构建删除条件
        LambdaQueryWrapper<BrowseHistory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BrowseHistory::getUserId, user.getId())
                .eq(targetType != null, BrowseHistory::getTargetType, targetType);

        browseHistoryMapper.delete(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteHistory(Long id) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 查询浏览历史
        BrowseHistory history = browseHistoryMapper.selectById(id);
        if (history == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "浏览记录不存在");
        }

        // 权限检查
        if (!history.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }

        browseHistoryMapper.deleteById(id);
    }

    /**
     * 构建浏览历史响应对象
     */
    private BrowseHistoryResponse buildBrowseHistoryResponse(BrowseHistory history) {
        BrowseHistoryResponse response = new BrowseHistoryResponse();
        BeanUtil.copyProperties(history, response);

        // 根据目标类型查询目标详情
        if (history.getTargetType() == 1) {
            // 帖子
            Post post = postMapper.selectById(history.getTargetId());
            if (post != null) {
                response.setTargetTitle(post.getTitle());
                response.setTargetDescription(post.getContent());
                response.setTargetImages(post.getImages());
                response.setTargetViewCount(post.getViewCount());
                response.setTargetLikeCount(post.getLikeCount());

                // 查询作者信息
                User author = userMapper.selectById(post.getUserId());
                if (author != null) {
                    response.setTargetAuthor(author.getNickname() != null
                            ? author.getNickname() : author.getUsername());
                }
            }
        } else if (history.getTargetType() == 2) {
            // 景点
            Attraction attraction = attractionMapper.selectById(history.getTargetId());
            if (attraction != null) {
                response.setTargetTitle(attraction.getName());
                response.setTargetDescription(attraction.getDescription());
                response.setTargetImages(attraction.getImages());
                response.setTargetViewCount(attraction.getViewCount());
                response.setTargetLikeCount(attraction.getLikeCount());

                // 查询负责人信息
                if (attraction.getManagerId() != null) {
                    User manager = userMapper.selectById(attraction.getManagerId());
                    if (manager != null) {
                        response.setTargetAuthor(manager.getNickname() != null
                                ? manager.getNickname() : manager.getUsername());
                    }
                }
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
