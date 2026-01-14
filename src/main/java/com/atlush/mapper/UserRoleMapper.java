package com.atlush.mapper;

import com.atlush.entity.UserRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联 Mapper 接口
 *
 * @author atlush
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {
}
