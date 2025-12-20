package com.shanhai.tourism.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shanhai.tourism.community.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评论Mapper
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
