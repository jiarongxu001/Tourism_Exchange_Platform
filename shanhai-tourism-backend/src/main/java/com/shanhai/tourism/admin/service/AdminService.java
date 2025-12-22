package com.shanhai.tourism.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanhai.tourism.admin.dto.*;
import com.shanhai.tourism.admin.entity.Category;
import com.shanhai.tourism.attraction.entity.Attraction;
import com.shanhai.tourism.auth.entity.User;
import com.shanhai.tourism.community.entity.Post;

import java.util.List;

/**
 * 管理员服务接口
 */
public interface AdminService {

    // ==================== 用户管理 ====================

    /**
     * 获取用户列表
     */
    IPage<User> getUserList(Page<User> page, String keyword, Integer status, Integer roleId);

    /**
     * 禁用/启用用户
     */
    void updateUserStatus(Long userId, Integer status);

    /**
     * 获取用户详情
     */
    User getUserDetail(Long userId);

    // ==================== 景点审核 ====================

    /**
     * 获取待审核景点列表
     */
    IPage<Attraction> getPendingAttractions(Page<Attraction> page);

    /**
     * 审核景点
     */
    void auditAttraction(Long attractionId, AuditRequest request);

    // ==================== 帖子审核 ====================

    /**
     * 获取待审核帖子列表
     */
    IPage<Post> getPendingPosts(Page<Post> page);

    /**
     * 审核帖子
     */
    void auditPost(Long postId, AuditRequest request);

    // ==================== 数据统计 ====================

    /**
     * 获取系统统计数据
     */
    SystemStatistics getSystemStatistics();

    /**
     * 获取访问趋势数据
     */
    List<VisitTrendDTO> getVisitTrend(Integer days);

    /**
     * 获取用户统计数据
     */
    UserStatistics getUserStatistics();

    /**
     * 获取景点统计数据
     */
    AttractionStatistics getAttractionStatistics();

    /**
     * 获取帖子统计数据
     */
    PostStatistics getPostStatistics();

    // ==================== 分类管理 ====================

    /**
     * 获取分类列表
     */
    IPage<Category> getCategoryList(Page<Category> page, String keyword);

    /**
     * 获取所有启用的分类
     */
    List<Category> getAllEnabledCategories();

    /**
     * 创建分类
     */
    void createCategory(Category category);

    /**
     * 更新分类
     */
    void updateCategory(Category category);

    /**
     * 删除分类
     */
    void deleteCategory(Long categoryId);
}
