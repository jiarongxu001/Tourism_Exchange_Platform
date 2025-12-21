package com.shanhai.tourism.recommend.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.shanhai.tourism.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 用户偏好实体
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_user_preference")
public class UserPreference extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 偏好类别
     */
    private String category;

    /**
     * 偏好分数
     */
    private BigDecimal score;
}
