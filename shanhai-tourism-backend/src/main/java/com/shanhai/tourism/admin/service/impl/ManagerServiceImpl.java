package com.shanhai.tourism.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.admin.service.ManagerService;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.attraction.mapper.AttractionMapper;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.common.exception.BusinessException;
import com.shanhai.tourism.common.util.UserContext;
import com.shanhai.tourism.community.entity.Comment;
import com.shanhai.tourism.community.entity.Post;
import com.shanhai.tourism.community.mapper.CommentMapper;
import com.shanhai.tourism.community.mapper.PostMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 景区负责人服务实现类
 */
@Service
@RequiredArgsConstructor
public class ManagerServiceImpl implements ManagerService {

    private final AttractionMapper attractionMapper;
    private final CommentMapper commentMapper;
    private final PostMapper postMapper;

    // ==================== 我的景点管理 ====================

    @Override
    public IPage<Attraction> getMyAttractions(Page<Attraction> page, Integer status) {
        User user = UserContext.getUser();

        LambdaQueryWrapper<Attraction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attraction::getManagerId, user.getId());

        if (status != null) {
            wrapper.eq(Attraction::getStatus, status);
        }

        wrapper.orderByDesc(Attraction::getCreateTime);

        return attractionMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createAttraction(Attraction attraction) {
        User user = UserContext.getUser();

        // 设置景区负责人ID
        attraction.setManagerId(user.getId());

        // 新建景点默认为待审核状态
        attraction.setStatus(2);

        // 初始化计数器
        if (attraction.getViewCount() == null) {
            attraction.setViewCount(0);
        }
        if (attraction.getLikeCount() == null) {
            attraction.setLikeCount(0);
        }
        if (attraction.getCollectionCount() == null) {
            attraction.setCollectionCount(0);
        }
        if (attraction.getCommentCount() == null) {
            attraction.setCommentCount(0);
        }

        attractionMapper.insert(attraction);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAttraction(Attraction attraction) {
        User user = UserContext.getUser();

        Attraction existingAttraction = attractionMapper.selectById(attraction.getId());
        if (existingAttraction == null) {
            throw new BusinessException("景点不存在");
        }

        // 检查权限：只能修改自己管理的景点
        if (!existingAttraction.getManagerId().equals(user.getId())) {
            throw new BusinessException("无权修改该景点");
        }

        // 保持原有的管理员ID和状态（修改后需要重新审核则另外调用submitAttractionForAudit）
        attraction.setManagerId(existingAttraction.getManagerId());

        attractionMapper.updateById(attraction);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAttraction(Long attractionId) {
        User user = UserContext.getUser();

        Attraction attraction = attractionMapper.selectById(attractionId);
        if (attraction == null) {
            throw new BusinessException("景点不存在");
        }

        // 检查权限
        if (!attraction.getManagerId().equals(user.getId())) {
            throw new BusinessException("无权删除该景点");
        }

        attractionMapper.deleteById(attractionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAttractionForAudit(Long attractionId) {
        User user = UserContext.getUser();

        Attraction attraction = attractionMapper.selectById(attractionId);
        if (attraction == null) {
            throw new BusinessException("景点不存在");
        }

        // 检查权限
        if (!attraction.getManagerId().equals(user.getId())) {
            throw new BusinessException("无权操作该景点");
        }

        // 只有下架状态的景点可以提交审核
        if (attraction.getStatus() != 0) {
            throw new BusinessException("只有下架状态的景点可以提交审核");
        }

        attraction.setStatus(2); // 设置为待审核状态
        attractionMapper.updateById(attraction);
    }

    // ==================== 景点评论管理 ====================

    @Override
    public IPage<Comment> getMyAttractionComments(Page<Comment> page, Long attractionId, Integer status) {
        User user = UserContext.getUser();

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();

        if (attractionId != null) {
            // 指定景点的评论
            Attraction attraction = attractionMapper.selectById(attractionId);
            if (attraction == null || !attraction.getManagerId().equals(user.getId())) {
                throw new BusinessException("无权查看该景点的评论");
            }

            wrapper.eq(Comment::getTargetType, 2) // 景点评论
                    .eq(Comment::getTargetId, attractionId);
        } else {
            // 获取我管理的所有景点
            LambdaQueryWrapper<Attraction> attractionWrapper = new LambdaQueryWrapper<>();
            attractionWrapper.eq(Attraction::getManagerId, user.getId());
            List<Attraction> attractions = attractionMapper.selectList(attractionWrapper);

            if (attractions.isEmpty()) {
                // 没有管理的景点，返回空结果
                return page;
            }

            List<Long> attractionIds = attractions.stream()
                    .map(Attraction::getId)
                    .collect(Collectors.toList());

            wrapper.eq(Comment::getTargetType, 2) // 景点评论
                    .in(Comment::getTargetId, attractionIds);
        }

        if (status != null) {
            wrapper.eq(Comment::getStatus, status);
        }

        wrapper.orderByDesc(Comment::getCreateTime);

        return commentMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long commentId) {
        User user = UserContext.getUser();

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }

        // 检查权限：评论必须是针对自己管理的景点
        if (comment.getTargetType() != 2) {
            throw new BusinessException("无权删除该评论");
        }

        Attraction attraction = attractionMapper.selectById(comment.getTargetId());
        if (attraction == null || !attraction.getManagerId().equals(user.getId())) {
            throw new BusinessException("无权删除该评论");
        }

        comment.setStatus(0); // 标记为删除
        commentMapper.updateById(comment);

        // 更新景点评论数
        if (attraction.getCommentCount() != null && attraction.getCommentCount() > 0) {
            attraction.setCommentCount(attraction.getCommentCount() - 1);
            attractionMapper.updateById(attraction);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replyComment(Long commentId, String content) {
        User user = UserContext.getUser();

        Comment parentComment = commentMapper.selectById(commentId);
        if (parentComment == null) {
            throw new BusinessException("评论不存在");
        }

        // 检查权限：评论必须是针对自己管理的景点
        if (parentComment.getTargetType() != 2) {
            throw new BusinessException("无权回复该评论");
        }

        Attraction attraction = attractionMapper.selectById(parentComment.getTargetId());
        if (attraction == null || !attraction.getManagerId().equals(user.getId())) {
            throw new BusinessException("无权回复该评论");
        }

        // 创建回复评论
        Comment reply = new Comment();
        reply.setUserId(user.getId());
        reply.setTargetType(parentComment.getTargetType());
        reply.setTargetId(parentComment.getTargetId());
        reply.setParentId(commentId);
        reply.setReplyToUserId(parentComment.getUserId());
        reply.setContent(content);
        reply.setLikeCount(0);
        reply.setStatus(1);

        commentMapper.insert(reply);

        // 更新景点评论数
        attraction.setCommentCount((attraction.getCommentCount() != null ? attraction.getCommentCount() : 0) + 1);
        attractionMapper.updateById(attraction);
    }

    // ==================== 话题活动发布 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishTopic(Post post) {
        User user = UserContext.getUser();

        post.setUserId(user.getId());
        post.setType(4); // 类型4表示话题活动
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setCollectionCount(0);
        post.setIsTop(0);
        post.setIsEssence(0);
        post.setStatus(1); // 景区负责人发布的话题直接通过，不需要审核

        postMapper.insert(post);
    }

    @Override
    public IPage<Post> getMyTopics(Page<Post> page) {
        User user = UserContext.getUser();

        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getUserId, user.getId())
                .eq(Post::getType, 4) // 话题活动
                .orderByDesc(Post::getCreateTime);

        return postMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTopic(Post post) {
        User user = UserContext.getUser();

        Post existingPost = postMapper.selectById(post.getId());
        if (existingPost == null) {
            throw new BusinessException("话题不存在");
        }

        // 检查权限
        if (!existingPost.getUserId().equals(user.getId())) {
            throw new BusinessException("无权修改该话题");
        }

        // 保持原有的用户ID和类型
        post.setUserId(existingPost.getUserId());
        post.setType(existingPost.getType());

        postMapper.updateById(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTopic(Long topicId) {
        User user = UserContext.getUser();

        Post post = postMapper.selectById(topicId);
        if (post == null) {
            throw new BusinessException("话题不存在");
        }

        // 检查权限
        if (!post.getUserId().equals(user.getId())) {
            throw new BusinessException("无权删除该话题");
        }

        post.setStatus(0); // 标记为删除
        postMapper.updateById(post);
    }
}
