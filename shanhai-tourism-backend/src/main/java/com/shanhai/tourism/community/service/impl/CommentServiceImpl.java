package com.shanhai.tourism.community.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.auth.mapper.UserMapper;
import com.shanhai.tourism.community.dto.CommentRequest;
import com.shanhai.tourism.community.dto.CommentResponse;
import com.shanhai.tourism.community.entity.Comment;
import com.shanhai.tourism.community.entity.Post;
import com.shanhai.tourism.community.mapper.CommentMapper;
import com.shanhai.tourism.community.mapper.PostMapper;
import com.shanhai.tourism.community.service.CommentService;
import com.shanhai.tourism.community.service.PostService;
import com.shanhai.tourism.common.exception.BusinessException;
import com.shanhai.tourism.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论Service实现类
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final PostService postService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Comment addComment(CommentRequest request) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 创建评论
        Comment comment = new Comment();
        BeanUtil.copyProperties(request, comment);
        comment.setUserId(user.getId());

        // 初始化点赞数
        comment.setLikeCount(0);

        // 如果父评论ID为null，设置为0（一级评论）
        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }

        commentMapper.insert(comment);

        // 更新目标的评论数
        if (request.getTargetType() == 1) {
            // 帖子评论数+1
            postService.updateCommentCount(request.getTargetId(), 1);
        }
        // TODO: 处理景点评论数

        return comment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        // 查询评论
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "评论不存在");
        }

        // 权限检查（只有管理员或作者本人可以删除）
        String username = getCurrentUsername();
        User user = getUserByUsername(username);
        if (user.getRoleId() != 1 && !comment.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }

        // 删除评论及其所有子评论
        deleteCommentWithChildren(id);

        // 更新目标的评论数
        if (comment.getTargetType() == 1) {
            // 计算删除的评论总数
            int deletedCount = countDeletedComments(id);
            postService.updateCommentCount(comment.getTargetId(), -deletedCount);
        }
        // TODO: 处理景点评论数
    }

    @Override
    public List<CommentResponse> getCommentTree(Integer targetType, Long targetId) {
        // 查询所有评论
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getTargetType, targetType)
                .eq(Comment::getTargetId, targetId)
                .orderByAsc(Comment::getCreateTime);

        List<Comment> comments = commentMapper.selectList(queryWrapper);

        // 转换为响应对象
        List<CommentResponse> commentResponses = comments.stream()
                .map(this::buildCommentResponse)
                .collect(Collectors.toList());

        // 构建树形结构
        return buildCommentTree(commentResponses);
    }

    @Override
    public List<CommentResponse> getCommentList(Integer targetType, Long targetId) {
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getTargetType, targetType)
                .eq(Comment::getTargetId, targetId)
                .orderByAsc(Comment::getCreateTime);

        List<Comment> comments = commentMapper.selectList(queryWrapper);

        return comments.stream()
                .map(this::buildCommentResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateLikeCount(Long id, int delta) {
        LambdaUpdateWrapper<Comment> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Comment::getId, id)
                .setSql("like_count = like_count + " + delta);
        commentMapper.update(null, updateWrapper);
    }

    /**
     * 删除评论及其所有子评论
     */
    private void deleteCommentWithChildren(Long parentId) {
        // 删除当前评论
        commentMapper.deleteById(parentId);

        // 查询并删除所有子评论
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getParentId, parentId);
        List<Comment> children = commentMapper.selectList(queryWrapper);

        for (Comment child : children) {
            deleteCommentWithChildren(child.getId());
        }
    }

    /**
     * 计算删除的评论总数
     */
    private int countDeletedComments(Long parentId) {
        int count = 1; // 当前评论

        // 查询所有子评论
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getParentId, parentId);
        List<Comment> children = commentMapper.selectList(queryWrapper);

        for (Comment child : children) {
            count += countDeletedComments(child.getId());
        }

        return count;
    }

    /**
     * 构建评论树形结构
     */
    private List<CommentResponse> buildCommentTree(List<CommentResponse> allComments) {
        // 创建ID到评论的映射
        Map<Long, CommentResponse> commentMap = allComments.stream()
                .collect(Collectors.toMap(CommentResponse::getId, comment -> comment));

        // 构建树形结构
        List<CommentResponse> rootComments = new ArrayList<>();

        for (CommentResponse comment : allComments) {
            if (comment.getParentId() == 0) {
                // 一级评论
                rootComments.add(comment);
            } else {
                // 子评论，添加到父评论的children中
                CommentResponse parent = commentMap.get(comment.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(comment);
                }
            }
        }

        return rootComments;
    }

    /**
     * 构建评论响应对象
     */
    private CommentResponse buildCommentResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        BeanUtil.copyProperties(comment, response);

        // 查询作者信息
        if (comment.getUserId() != null) {
            User author = userMapper.selectById(comment.getUserId());
            if (author != null) {
                response.setUsername(author.getNickname() != null ? author.getNickname() : author.getUsername());
                response.setUserAvatar(author.getAvatar());
            }
        }

        // 查询回复对象信息
        if (comment.getReplyToUserId() != null) {
            User replyToUser = userMapper.selectById(comment.getReplyToUserId());
            if (replyToUser != null) {
                response.setReplyToUsername(replyToUser.getNickname() != null ? replyToUser.getNickname() : replyToUser.getUsername());
            }
        }

        // TODO: 查询当前用户是否已点赞
        response.setIsLiked(false);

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
