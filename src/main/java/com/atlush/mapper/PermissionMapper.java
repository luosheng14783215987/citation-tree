package com.atlush.mapper;

import com.atlush.entity.Permission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 权限 Mapper 接口
 *
 * @author atlush
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {
}
