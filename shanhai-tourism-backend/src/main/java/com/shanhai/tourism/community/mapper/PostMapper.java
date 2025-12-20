package com.shanhai.tourism.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shanhai.tourism.community.entity.Post;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子Mapper
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Mapper
public interface PostMapper extends BaseMapper<Post> {
}
