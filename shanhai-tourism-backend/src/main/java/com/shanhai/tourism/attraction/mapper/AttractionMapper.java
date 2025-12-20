package com.shanhai.tourism.attraction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shanhai.tourism.attraction.entity.Attraction;
import org.apache.ibatis.annotations.Mapper;

/**
 * 景点Mapper接口
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Mapper
public interface AttractionMapper extends BaseMapper<Attraction> {
}
