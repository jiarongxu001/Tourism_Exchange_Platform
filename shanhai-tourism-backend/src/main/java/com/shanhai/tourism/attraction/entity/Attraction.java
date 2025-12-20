package com.shanhai.tourism.attraction.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.shanhai.tourism.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 景点实体
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_attraction")
public class Attraction extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 景点名称
     */
    private String name;

    /**
     * 景点描述
     */
    private String description;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区县
     */
    private String district;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 景点分类
     */
    private String category;

    /**
     * 景点等级（如5A、4A）
     */
    private String level;

    /**
     * 门票价格
     */
    private BigDecimal ticketPrice;

    /**
     * 开放时间
     */
    private String openingHours;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 景点图片（JSON数组）
     */
    private String images;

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
     * 收藏次数
     */
    private Integer collectionCount;

    /**
     * 评论次数
     */
    private Integer commentCount;

    /**
     * 评分（0-5）
     */
    private BigDecimal rating;

    /**
     * 景区负责人ID
     */
    private Long managerId;

    /**
     * 状态：0-下架，1-上架，2-待审核
     */
    private Integer status;
}
