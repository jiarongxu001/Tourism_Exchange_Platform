package com.shanhai.tourism.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shanhai.tourism.community.entity.Like;
import org.apache.ibatis.annotations.Mapper;

/**
 * 点赞Mapper
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Mapper
public interface LikeMapper extends BaseMapper<Like> {
}
