package com.shanhai.tourism.collection.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.shanhai.tourism.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 收藏实体
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_collection")
public class Collection extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 收藏用户ID
     */
    private Long userId;

    /**
     * 收藏目标类型：1-帖子，2-景点
     */
    private Integer targetType;

    /**
     * 收藏目标ID
     */
    private Long targetId;

    /**
     * 收藏夹名称
     */
    private String folderName;
}
