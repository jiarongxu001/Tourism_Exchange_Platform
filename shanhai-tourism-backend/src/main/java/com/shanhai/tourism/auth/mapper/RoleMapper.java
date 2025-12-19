package com.shanhai.tourism.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shanhai.tourism.auth.entity.Role;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色Mapper接口
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
}
