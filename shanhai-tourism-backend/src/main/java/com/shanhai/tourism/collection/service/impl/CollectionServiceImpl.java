package com.shanhai.tourism.collection.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.attraction.mapper.AttractionMapper;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.auth.mapper.UserMapper;
import com.shanhai.tourism.collection.dto.CollectionRequest;
import com.shanhai.tourism.collection.dto.CollectionResponse;
import com.shanhai.tourism.collection.entity.Collection;
import com.shanhai.tourism.collection.mapper.CollectionMapper;
import com.shanhai.tourism.collection.service.CollectionService;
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
 * 收藏Service实现类
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class CollectionServiceImpl implements CollectionService {

    private final CollectionMapper collectionMapper;
    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final AttractionMapper attractionMapper;
    private final PostService postService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCollection(CollectionRequest request) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 检查是否已收藏
        if (isCollected(request.getTargetType(), request.getTargetId())) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "已经收藏过了");
        }

        // 创建收藏记录
        Collection collection = new Collection();
        collection.setUserId(user.getId());
        collection.setTargetType(request.getTargetType());
        collection.setTargetId(request.getTargetId());
        collection.setFolderName(StrUtil.isNotBlank(request.getFolderName())
                ? request.getFolderName() : "默认收藏夹");

        collectionMapper.insert(collection);

        // 更新目标的收藏数
        updateTargetCollectionCount(request.getTargetType(), request.getTargetId(), 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeCollection(Integer targetType, Long targetId) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 查询收藏记录
        LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collection::getUserId, user.getId())
                .eq(Collection::getTargetType, targetType)
                .eq(Collection::getTargetId, targetId);

        Collection collection = collectionMapper.selectOne(queryWrapper);
        if (collection == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "还未收藏");
        }

        // 删除收藏记录
        collectionMapper.deleteById(collection.getId());

        // 更新目标的收藏数
        updateTargetCollectionCount(targetType, targetId, -1);
    }

    @Override
    public boolean isCollected(Integer targetType, Long targetId) {
        try {
            // 获取当前用户
            String username = getCurrentUsername();
            User user = getUserByUsername(username);

            // 查询收藏记录
            LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Collection::getUserId, user.getId())
                    .eq(Collection::getTargetType, targetType)
                    .eq(Collection::getTargetId, targetId);

            return collectionMapper.selectCount(queryWrapper) > 0;
        } catch (BusinessException e) {
            // 未登录时返回false
            return false;
        }
    }

    @Override
    public Page<CollectionResponse> getUserCollections(Integer targetType, Integer pageNum, Integer pageSize) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 构建查询条件
        LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collection::getUserId, user.getId())
                .eq(targetType != null, Collection::getTargetType, targetType)
                .orderByDesc(Collection::getCreateTime);

        // 分页查询
        Page<Collection> page = new Page<>(pageNum, pageSize);
        Page<Collection> collectionPage = collectionMapper.selectPage(page, queryWrapper);

        // 转换为响应对象
        Page<CollectionResponse> responsePage = new Page<>();
        BeanUtil.copyProperties(collectionPage, responsePage, "records");

        List<CollectionResponse> responseList = collectionPage.getRecords().stream()
                .map(this::buildCollectionResponse)
                .collect(Collectors.toList());
        responsePage.setRecords(responseList);

        return responsePage;
    }

    @Override
    public List<CollectionResponse> getUserCollectionList(Integer targetType) {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 构建查询条件
        LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collection::getUserId, user.getId())
                .eq(targetType != null, Collection::getTargetType, targetType)
                .orderByDesc(Collection::getCreateTime);

        List<Collection> collections = collectionMapper.selectList(queryWrapper);

        return collections.stream()
                .map(this::buildCollectionResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getFolders() {
        // 获取当前用户
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // 查询用户的所有收藏夹
        LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collection::getUserId, user.getId())
                .select(Collection::getFolderName)
                .groupBy(Collection::getFolderName);

        List<Collection> collections = collectionMapper.selectList(queryWrapper);
        return collections.stream()
                .map(Collection::getFolderName)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 构建收藏响应对象
     */
    private CollectionResponse buildCollectionResponse(Collection collection) {
        CollectionResponse response = new CollectionResponse();
        BeanUtil.copyProperties(collection, response);

        // 根据目标类型查询目标详情
        if (collection.getTargetType() == 1) {
            // 帖子
            Post post = postMapper.selectById(collection.getTargetId());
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
        } else if (collection.getTargetType() == 2) {
            // 景点
            Attraction attraction = attractionMapper.selectById(collection.getTargetId());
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
     * 更新目标的收藏数
     */
    private void updateTargetCollectionCount(Integer targetType, Long targetId, int delta) {
        if (targetType == 1) {
            // 帖子
            postService.updateCollectionCount(targetId, delta);
        }
        // TODO: 更新景点收藏数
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
