package com.shanhai.tourism.collection.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.shanhai.tourism.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 浏览历史实体
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_browse_history")
public class BrowseHistory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 浏览目标类型：1-帖子，2-景点
     */
    private Integer targetType;

    /**
     * 浏览目标ID
     */
    private Long targetId;

    /**
     * 浏览时间
     */
    @TableField("browse_time")
    private LocalDateTime browseTime;

    /**
     * 浏览时长（秒）
     */
    private Integer duration;
}
