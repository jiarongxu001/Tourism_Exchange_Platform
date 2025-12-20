package com.shanhai.tourism.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.auth.mapper.UserMapper;
import com.shanhai.tourism.community.entity.Like;
import com.shanhai.tourism.community.mapper.LikeMapper;
import com.shanhai.tourism.community.service.CommentService;
import com.shanhai.tourism.community.service.LikeService;
import com.shanhai.tourism.community.service.PostService;
import com.shanhai.tourism.common.exception.BusinessException;
import com.shanhai.tourism.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 点赞Service实现类
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final LikeMapper likeMapper;
    private final UserMapper userMapper;
    private final PostService postService;
    private final CommentService commentService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Integer targetType, Long targetId) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 检查是否已点赞
        if (isLiked(targetType, targetId)) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "已经点赞过了");
        }

        // 创建点赞记录
        Like like = new Like();
        like.setUserId(user.getId());
        like.setTargetType(targetType);
        like.setTargetId(targetId);

        likeMapper.insert(like);

        // 更新目标的点赞数
        updateTargetLikeCount(targetType, targetId, 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlike(Integer targetType, Long targetId) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 查询点赞记录
        LambdaQueryWrapper<Like> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Like::getUserId, user.getId())
                .eq(Like::getTargetType, targetType)
                .eq(Like::getTargetId, targetId);

        Like like = likeMapper.selectOne(queryWrapper);
        if (like == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "还未点赞");
        }

        // 删除点赞记录
        likeMapper.deleteById(like.getId());

        // 更新目标的点赞数
        updateTargetLikeCount(targetType, targetId, -1);
    }

    @Override
    public boolean isLiked(Integer targetType, Long targetId) {
        try {
            // 获取当前用户
            String username = getCurrentUsername();
            User user = getUserByUsername(username);

            // 查询点赞记录
            LambdaQueryWrapper<Like> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Like::getUserId, user.getId())
                    .eq(Like::getTargetType, targetType)
                    .eq(Like::getTargetId, targetId);

            return likeMapper.selectCount(queryWrapper) > 0;
        } catch (BusinessException e) {
            // 未登录时返回false
            return false;
        }
    }

    /**
     * 更新目标的点赞数
     */
    private void updateTargetLikeCount(Integer targetType, Long targetId, int delta) {
        switch (targetType) {
            case 1:
                // 帖子
                postService.updateLikeCount(targetId, delta);
                break;
            case 2:
                // 景点
                // TODO: 更新景点点赞数
                break;
            case 3:
                // 评论
                commentService.updateLikeCount(targetId, delta);
                break;
            default:
                throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的目标类型");
        }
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
