package com.atlush.mapper;

import com.atlush.entity.RolePermission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色权限关联 Mapper 接口
 *
 * @author atlush
 */
@Mapper
public interface RolePermissionMapper extends BaseMapper<RolePermission> {
}
