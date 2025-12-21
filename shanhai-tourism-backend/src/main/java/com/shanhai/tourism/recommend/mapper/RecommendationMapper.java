package com.shanhai.tourism.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shanhai.tourism.recommend.entity.Recommendation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 推荐记录Mapper
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Mapper
public interface RecommendationMapper extends BaseMapper<Recommendation> {
}
