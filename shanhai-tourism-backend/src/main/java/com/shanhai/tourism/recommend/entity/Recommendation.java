package com.shanhai.tourism.recommend.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.shanhai.tourism.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 推荐记录实体
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_recommendation")
public class Recommendation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 推荐目标类型：1-帖子，2-景点
     */
    private Integer targetType;

    /**
     * 推荐目标ID
     */
    private Long targetId;

    /**
     * 推荐分数
     */
    private BigDecimal score;

    /**
     * 推荐理由
     */
    private String reason;
}
