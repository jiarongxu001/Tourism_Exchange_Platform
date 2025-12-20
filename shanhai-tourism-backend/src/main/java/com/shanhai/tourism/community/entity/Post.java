package com.shanhai.tourism.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.shanhai.tourism.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帖子实体
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_post")
public class Post extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 发帖用户ID
     */
    private Long userId;

    /**
     * 关联景点ID
     */
    private Long attractionId;

    /**
     * 帖子标题
     */
    private String title;

    /**
     * 帖子内容
     */
    private String content;

    /**
     * 图片列表（JSON数组）
     */
    private String images;

    /**
     * 帖子类型：1-游记，2-攻略，3-问答，4-其他
     */
    private Integer type;

    /**
     * 标签（逗号分隔）
     */
    private String tags;

    /**
     * 浏览次数
     */
    private Integer viewCount;

    /**
     * 点赞次数
     */
    private Integer likeCount;

    /**
     * 评论次数
     */
    private Integer commentCount;

    /**
     * 收藏次数
     */
    private Integer collectionCount;

    /**
     * 是否置顶：0-否，1-是
     */
    private Integer isTop;

    /**
     * 是否精华：0-否，1-是
     */
    private Integer isEssence;

    /**
     * 状态：0-删除，1-正常，2-审核中
     */
    private Integer status;
}
