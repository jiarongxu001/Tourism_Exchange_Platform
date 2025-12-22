package com.shanhai.tourism.community.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.attraction.mapper.AttractionMapper;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.auth.mapper.UserMapper;
import com.shanhai.tourism.community.dto.PostAuditRequest;
import com.shanhai.tourism.community.dto.PostQueryRequest;
import com.shanhai.tourism.community.dto.PostRequest;
import com.shanhai.tourism.community.dto.PostResponse;
import com.shanhai.tourism.community.entity.Post;
import com.shanhai.tourism.community.mapper.PostMapper;
import com.shanhai.tourism.community.service.PostService;
import com.shanhai.tourism.common.exception.BusinessException;
import com.shanhai.tourism.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 帖子Service实现类
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final AttractionMapper attractionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Post createPost(PostRequest request) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 创建帖子
        Post post = new Post();
        BeanUtil.copyProperties(request, post);
        post.setUserId(user.getId());

        // 初始化统计数据
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setCollectionCount(0);
        post.setIsTop(0);
        post.setIsEssence(0);

        // 根据角色设置状态（管理员发布直接通过，普通用户需审核）
        if (user.getRoleId() == 1) {
            post.setStatus(1); // 管理员发布直接通过
        } else {
            post.setStatus(2); // 普通用户发布待审核
        }

        postMapper.insert(post);
        return post;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Post updatePost(PostRequest request) {
        if (request.getId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "帖子ID不能为空");
        }

        // 查询帖子
        Post post = postMapper.selectById(request.getId());
        if (post == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "帖子不存在");
        }

        // 权限检查（只有管理员或作者本人可以编辑）
        String username = getCurrentUsername();
        User user = getUserByUsername(username);
        if (user.getRoleId() != 1 && !post.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }

        // 更新帖子信息
        BeanUtil.copyProperties(request, post, "id", "userId", "viewCount", "likeCount",
                "commentCount", "collectionCount", "isTop", "isEssence", "createTime");

        // 非管理员修改后需要重新审核
        if (user.getRoleId() != 1) {
            post.setStatus(2); // 待审核
        }

        postMapper.updateById(post);
        return post;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long id) {
        // 查询帖子
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "帖子不存在");
        }

        // 权限检查
        String username = getCurrentUsername();
        User user = getUserByUsername(username);
        if (user.getRoleId() != 1 && !post.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }

        // 逻辑删除
        postMapper.deleteById(id);
    }

    @Override
    public PostResponse getPostById(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "帖子不存在");
        }

        return buildPostResponse(post);
    }

    @Override
    public Page<PostResponse> pagePost(PostQueryRequest request) {
        // 构建查询条件
        LambdaQueryWrapper<Post> queryWrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (StrUtil.isNotBlank(request.getKeyword())) {
            queryWrapper.like(Post::getTitle, request.getKeyword())
                    .or()
                    .like(Post::getContent, request.getKeyword());
        }

        // 帖子类型筛选
        queryWrapper.eq(request.getType() != null, Post::getType, request.getType());

        // 用户筛选
        queryWrapper.eq(request.getUserId() != null, Post::getUserId, request.getUserId());

        // 景点筛选
        queryWrapper.eq(request.getAttractionId() != null, Post::getAttractionId, request.getAttractionId());

        // 标签筛选
        if (StrUtil.isNotBlank(request.getTag())) {
            queryWrapper.like(Post::getTags, request.getTag());
        }

        // 状态筛选
        queryWrapper.eq(request.getStatus() != null, Post::getStatus, request.getStatus());

        // 精华筛选
        queryWrapper.eq(request.getIsEssence() != null, Post::getIsEssence, request.getIsEssence());

        // 置顶帖子优先
        queryWrapper.orderByDesc(Post::getIsTop);

        // 排序
        String orderBy = request.getOrderBy();
        boolean isAsc = "asc".equalsIgnoreCase(request.getOrder());

        switch (orderBy) {
            case "viewCount":
                queryWrapper.orderBy(true, isAsc, Post::getViewCount);
                break;
            case "likeCount":
                queryWrapper.orderBy(true, isAsc, Post::getLikeCount);
                break;
            case "commentCount":
                queryWrapper.orderBy(true, isAsc, Post::getCommentCount);
                break;
            default:
                queryWrapper.orderBy(true, isAsc, Post::getCreateTime);
                break;
        }

        // 分页查询
        Page<Post> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Post> postPage = postMapper.selectPage(page, queryWrapper);

        // 转换为响应对象
        Page<PostResponse> responsePage = new Page<>();
        BeanUtil.copyProperties(postPage, responsePage, "records");

        List<PostResponse> responseList = postPage.getRecords().stream()
                .map(this::buildPostResponse)
                .collect(Collectors.toList());
        responsePage.setRecords(responseList);

        return responsePage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditPost(PostAuditRequest request) {
        // 查询帖子
        Post post = postMapper.selectById(request.getPostId());
        if (post == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "帖子不存在");
        }

        // 检查是否是待审核状态
        if (post.getStatus() != 2) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "该帖子不是待审核状态");
        }

        // 更新状态
        LambdaUpdateWrapper<Post> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Post::getId, request.getPostId())
                .set(Post::getStatus, request.getStatus());

        postMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long id) {
        LambdaUpdateWrapper<Post> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Post::getId, id)
                .setSql("view_count = view_count + 1");
        postMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateLikeCount(Long id, int delta) {
        LambdaUpdateWrapper<Post> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Post::getId, id)
                .setSql("like_count = like_count + " + delta);
        postMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCommentCount(Long id, int delta) {
        LambdaUpdateWrapper<Post> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Post::getId, id)
                .setSql("comment_count = comment_count + " + delta);
        postMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCollectionCount(Long id, int delta) {
        LambdaUpdateWrapper<Post> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Post::getId, id)
                .setSql("collection_count = collection_count + " + delta);
        postMapper.update(null, updateWrapper);
    }

    @Override
    public List<PostResponse> getHotPosts(int limit) {
        LambdaQueryWrapper<Post> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Post::getStatus, 1) // 只查询正常状态的帖子
                .orderByDesc(Post::getViewCount)
                .last("LIMIT " + limit);

        List<Post> posts = postMapper.selectList(queryWrapper);
        return posts.stream()
                .map(this::buildPostResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponse> getRecommendPosts(int limit) {
        LambdaQueryWrapper<Post> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Post::getStatus, 1) // 只查询正常状态的帖子
                .orderByDesc(Post::getIsEssence)
                .orderByDesc(Post::getLikeCount)
                .orderByDesc(Post::getViewCount)
                .last("LIMIT " + limit);

        List<Post> posts = postMapper.selectList(queryWrapper);
        return posts.stream()
                .map(this::buildPostResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void topPost(Long id, Integer isTop) {
        LambdaUpdateWrapper<Post> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Post::getId, id)
                .set(Post::getIsTop, isTop);
        postMapper.update(null, updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void essencePost(Long id, Integer isEssence) {
        LambdaUpdateWrapper<Post> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Post::getId, id)
                .set(Post::getIsEssence, isEssence);
        postMapper.update(null, updateWrapper);
    }

    /**
     * 构建帖子响应对象
     */
    private PostResponse buildPostResponse(Post post) {
        PostResponse response = new PostResponse();
        BeanUtil.copyProperties(post, response);

        // 查询作者信息
        if (post.getUserId() != null) {
            User author = userMapper.selectById(post.getUserId());
            if (author != null) {
                response.setUsername(author.getNickname() != null ? author.getNickname() : author.getUsername());
                response.setUserAvatar(author.getAvatar());
            }
        }

        // 查询景点信息
        if (post.getAttractionId() != null) {
            Attraction attraction = attractionMapper.selectById(post.getAttractionId());
            if (attraction != null) {
                response.setAttractionName(attraction.getName());
            }
        }

        // TODO: 查询当前用户是否已点赞、已收藏
        response.setIsLiked(false);
        response.setIsCollected(false);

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
