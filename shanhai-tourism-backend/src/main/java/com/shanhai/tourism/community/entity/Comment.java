package com.shanhai.tourism.community.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.shanhai.tourism.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评论实体
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_comment")
public class Comment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 评论用户ID
     */
    private Long userId;

    /**
     * 评论目标类型：1-帖子，2-景点
     */
    private Integer targetType;

    /**
     * 评论目标ID
     */
    private Long targetId;

    /**
     * 父评论ID（0表示一级评论）
     */
    private Long parentId;

    /**
     * 回复给谁（用户ID）
     */
    private Long replyToUserId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 图片列表（JSON数组）
     */
    private String images;

    /**
     * 点赞次数
     */
    private Integer likeCount;

    /**
     * 状态：0-删除，1-正常
     */
    private Integer status;
}
