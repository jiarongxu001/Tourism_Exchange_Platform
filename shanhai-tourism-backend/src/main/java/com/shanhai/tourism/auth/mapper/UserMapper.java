package com.shanhai.tourism.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shanhai.tourism.auth.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
