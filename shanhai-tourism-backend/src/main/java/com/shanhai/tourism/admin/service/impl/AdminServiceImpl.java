package com.shanhai.tourism.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.admin.dto.*;
import com.shanhai.tourism.admin.entity.Category;
import com.shanhai.tourism.admin.mapper.CategoryMapper;
import com.shanhai.tourism.admin.service.AdminService;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.attraction.mapper.AttractionMapper;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.auth.mapper.UserMapper;
import com.shanhai.tourism.collection.entity.Collection;
import com.shanhai.tourism.collection.mapper.CollectionMapper;
import com.shanhai.tourism.community.entity.Post;
import com.shanhai.tourism.community.mapper.PostMapper;
import com.shanhai.tourism.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理员服务实现类
 */
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserMapper userMapper;
    private final AttractionMapper attractionMapper;
    private final PostMapper postMapper;
    private final CategoryMapper categoryMapper;
    private final CollectionMapper collectionMapper;

    // ==================== 用户管理 ====================

    @Override
    public IPage<User> getUserList(Page<User> page, String keyword, Integer status, Integer roleId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword)
                    .or().like(User::getPhone, keyword));
        }

        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }

        if (roleId != null) {
            wrapper.eq(User::getRoleId, roleId);
        }

        wrapper.orderByDesc(User::getCreateTime);

        return userMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public User getUserDetail(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        // 清除密码信息
        user.setPassword(null);
        return user;
    }

    // ==================== 景点审核 ====================

    @Override
    public IPage<Attraction> getPendingAttractions(Page<Attraction> page) {
        LambdaQueryWrapper<Attraction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attraction::getStatus, 2) // 待审核
                .orderByAsc(Attraction::getCreateTime);

        return attractionMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditAttraction(Long attractionId, AuditRequest request) {
        Attraction attraction = attractionMapper.selectById(attractionId);
        if (attraction == null) {
            throw new BusinessException("景点不存在");
        }

        if (attraction.getStatus() != 2) {
            throw new BusinessException("该景点不是待审核状态");
        }

        // 1-通过，2-拒绝 -> 转换为景点状态 1-上架，0-下架
        Integer status = request.getStatus() == 1 ? 1 : 0;
        attraction.setStatus(status);
        attractionMapper.updateById(attraction);

        // TODO: 可以发送通知给景点创建者
    }

    // ==================== 帖子审核 ====================

    @Override
    public IPage<Post> getPendingPosts(Page<Post> page) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getStatus, 2) // 审核中
                .orderByAsc(Post::getCreateTime);

        return postMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditPost(Long postId, AuditRequest request) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        if (post.getStatus() != 2) {
            throw new BusinessException("该帖子不是待审核状态");
        }

        // 1-通过，2-拒绝 -> 转换为帖子状态 1-正常，0-删除
        Integer status = request.getStatus() == 1 ? 1 : 0;
        post.setStatus(status);
        postMapper.updateById(post);

        // TODO: 可以发送通知给帖子作者
    }

    // ==================== 数据统计 ====================

    @Override
    public SystemStatistics getSystemStatistics() {
        SystemStatistics statistics = new SystemStatistics();

        statistics.setUserStatistics(getUserStatistics());
        statistics.setAttractionStatistics(getAttractionStatistics());
        statistics.setPostStatistics(getPostStatistics());

        // 今日访问量和活跃用户（简化实现，实际应从访问日志表获取）
        statistics.setTodayVisits(0L);
        statistics.setTotalVisits(0L);
        statistics.setTodayActiveUsers(0L);

        return statistics;
    }

    @Override
    public List<VisitTrendDTO> getVisitTrend(Integer days) {
        List<VisitTrendDTO> trendList = new ArrayList<>();

        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime startTime = date.atStartOfDay();
            LocalDateTime endTime = date.plusDays(1).atStartOfDay();

            // 获取当天新增用户数
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.between(User::getCreateTime, startTime, endTime);
            Long newUsers = userMapper.selectCount(userWrapper);

            // 获取当天活跃用户数（最后登录时间在当天）
            LambdaQueryWrapper<User> activeWrapper = new LambdaQueryWrapper<>();
            activeWrapper.between(User::getLastLoginTime, startTime, endTime);
            Long activeUsers = userMapper.selectCount(activeWrapper);

            // 简化实现，访问量设为0（实际应从访问日志表获取）
            Long visits = 0L;

            trendList.add(new VisitTrendDTO(date.toString(), visits, newUsers, activeUsers));
        }

        return trendList;
    }

    @Override
    public UserStatistics getUserStatistics() {
        UserStatistics statistics = new UserStatistics();

        // 总用户数
        statistics.setTotalUsers(userMapper.selectCount(null));

        // 今日新增
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<User> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(User::getCreateTime, todayStart);
        statistics.setTodayNewUsers(userMapper.selectCount(todayWrapper));

        // 本月新增
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LambdaQueryWrapper<User> monthWrapper = new LambdaQueryWrapper<>();
        monthWrapper.ge(User::getCreateTime, monthStart);
        statistics.setMonthNewUsers(userMapper.selectCount(monthWrapper));

        // 上月新增（用于计算增长率）
        LocalDateTime lastMonthStart = monthStart.minusMonths(1);
        LambdaQueryWrapper<User> lastMonthWrapper = new LambdaQueryWrapper<>();
        lastMonthWrapper.between(User::getCreateTime, lastMonthStart, monthStart);
        Long lastMonthNewUsers = userMapper.selectCount(lastMonthWrapper);

        // 计算增长率
        if (lastMonthNewUsers > 0) {
            BigDecimal growth = new BigDecimal(statistics.getMonthNewUsers() - lastMonthNewUsers)
                    .divide(new BigDecimal(lastMonthNewUsers), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100));
            statistics.setGrowthRate(growth);
        } else {
            statistics.setGrowthRate(BigDecimal.ZERO);
        }

        // 活跃用户（近7天有登录）
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        LambdaQueryWrapper<User> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.ge(User::getLastLoginTime, weekAgo);
        statistics.setActiveUsers(userMapper.selectCount(activeWrapper));

        // 按角色统计
        LambdaQueryWrapper<User> normalWrapper = new LambdaQueryWrapper<>();
        normalWrapper.eq(User::getRoleId, 1); // 假设roleId=1是普通用户
        statistics.setNormalUsers(userMapper.selectCount(normalWrapper));

        LambdaQueryWrapper<User> managerWrapper = new LambdaQueryWrapper<>();
        managerWrapper.eq(User::getRoleId, 2); // 假设roleId=2是景区负责人
        statistics.setManagerUsers(userMapper.selectCount(managerWrapper));

        LambdaQueryWrapper<User> adminWrapper = new LambdaQueryWrapper<>();
        adminWrapper.eq(User::getRoleId, 3); // 假设roleId=3是管理员
        statistics.setAdminUsers(userMapper.selectCount(adminWrapper));

        // 禁用用户
        LambdaQueryWrapper<User> bannedWrapper = new LambdaQueryWrapper<>();
        bannedWrapper.eq(User::getStatus, 0);
        statistics.setBannedUsers(userMapper.selectCount(bannedWrapper));

        return statistics;
    }

    @Override
    public AttractionStatistics getAttractionStatistics() {
        AttractionStatistics statistics = new AttractionStatistics();

        // 总景点数
        statistics.setTotalAttractions(attractionMapper.selectCount(null));

        // 各状态景点数
        LambdaQueryWrapper<Attraction> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Attraction::getStatus, 2);
        statistics.setPendingAttractions(attractionMapper.selectCount(pendingWrapper));

        LambdaQueryWrapper<Attraction> approvedWrapper = new LambdaQueryWrapper<>();
        approvedWrapper.eq(Attraction::getStatus, 1);
        statistics.setApprovedAttractions(attractionMapper.selectCount(approvedWrapper));

        LambdaQueryWrapper<Attraction> rejectedWrapper = new LambdaQueryWrapper<>();
        rejectedWrapper.eq(Attraction::getStatus, 0);
        statistics.setRejectedAttractions(attractionMapper.selectCount(rejectedWrapper));

        // 今日新增
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<Attraction> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(Attraction::getCreateTime, todayStart);
        statistics.setTodayNewAttractions(attractionMapper.selectCount(todayWrapper));

        // 本月新增
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LambdaQueryWrapper<Attraction> monthWrapper = new LambdaQueryWrapper<>();
        monthWrapper.ge(Attraction::getCreateTime, monthStart);
        statistics.setMonthNewAttractions(attractionMapper.selectCount(monthWrapper));

        // 总浏览量和收藏量（需要汇总）
        List<Attraction> allAttractions = attractionMapper.selectList(null);
        long totalViews = allAttractions.stream()
                .mapToLong(a -> a.getViewCount() != null ? a.getViewCount() : 0)
                .sum();
        long totalCollections = allAttractions.stream()
                .mapToLong(a -> a.getCollectionCount() != null ? a.getCollectionCount() : 0)
                .sum();

        statistics.setTotalViews(totalViews);
        statistics.setTotalCollections(totalCollections);

        return statistics;
    }

    @Override
    public PostStatistics getPostStatistics() {
        PostStatistics statistics = new PostStatistics();

        // 总帖子数
        statistics.setTotalPosts(postMapper.selectCount(null));

        // 各状态帖子数
        LambdaQueryWrapper<Post> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Post::getStatus, 2);
        statistics.setPendingPosts(postMapper.selectCount(pendingWrapper));

        LambdaQueryWrapper<Post> approvedWrapper = new LambdaQueryWrapper<>();
        approvedWrapper.eq(Post::getStatus, 1);
        statistics.setApprovedPosts(postMapper.selectCount(approvedWrapper));

        LambdaQueryWrapper<Post> rejectedWrapper = new LambdaQueryWrapper<>();
        rejectedWrapper.eq(Post::getStatus, 0);
        statistics.setRejectedPosts(postMapper.selectCount(rejectedWrapper));

        // 今日新增
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<Post> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(Post::getCreateTime, todayStart);
        statistics.setTodayNewPosts(postMapper.selectCount(todayWrapper));

        // 本月新增
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LambdaQueryWrapper<Post> monthWrapper = new LambdaQueryWrapper<>();
        monthWrapper.ge(Post::getCreateTime, monthStart);
        statistics.setMonthNewPosts(postMapper.selectCount(monthWrapper));

        // 总评论数和点赞数（需要汇总）
        List<Post> allPosts = postMapper.selectList(null);
        long totalComments = allPosts.stream()
                .mapToLong(p -> p.getCommentCount() != null ? p.getCommentCount() : 0)
                .sum();
        long totalLikes = allPosts.stream()
                .mapToLong(p -> p.getLikeCount() != null ? p.getLikeCount() : 0)
                .sum();

        statistics.setTotalComments(totalComments);
        statistics.setTotalLikes(totalLikes);

        return statistics;
    }

    // ==================== 分类管理 ====================

    @Override
    public IPage<Category> getCategoryList(Page<Category> page, String keyword) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Category::getName, keyword);
        }

        wrapper.orderByAsc(Category::getSortOrder)
                .orderByDesc(Category::getCreateTime);

        return categoryMapper.selectPage(page, wrapper);
    }

    @Override
    public List<Category> getAllEnabledCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1)
                .orderByAsc(Category::getSortOrder);

        return categoryMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createCategory(Category category) {
        // 检查分类名称是否已存在
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getName, category.getName());
        Long count = categoryMapper.selectCount(wrapper);

        if (count > 0) {
            throw new BusinessException("分类名称已存在");
        }

        if (category.getStatus() == null) {
            category.setStatus(1);
        }

        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }

        categoryMapper.insert(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(Category category) {
        Category existingCategory = categoryMapper.selectById(category.getId());
        if (existingCategory == null) {
            throw new BusinessException("分类不存在");
        }

        // 检查分类名称是否与其他分类重复
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getName, category.getName())
                .ne(Category::getId, category.getId());
        Long count = categoryMapper.selectCount(wrapper);

        if (count > 0) {
            throw new BusinessException("分类名称已存在");
        }

        categoryMapper.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        // 检查是否有景点使用该分类
        LambdaQueryWrapper<Attraction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attraction::getCategory, category.getName());
        Long count = attractionMapper.selectCount(wrapper);

        if (count > 0) {
            throw new BusinessException("该分类下还有景点，无法删除");
        }

        categoryMapper.deleteById(categoryId);
    }
}
