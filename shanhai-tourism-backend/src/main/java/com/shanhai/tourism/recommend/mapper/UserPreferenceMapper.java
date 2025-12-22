package com.shanhai.tourism.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shanhai.tourism.recommend.entity.UserPreference;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户偏好Mapper
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Mapper
public interface UserPreferenceMapper extends BaseMapper<UserPreference> {
}
