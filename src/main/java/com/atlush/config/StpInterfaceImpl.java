package com.atlush.config;

import cn.dev33.satoken.stp.StpInterface;
import com.atlush.entity.Permission;
import com.atlush.entity.Role;
import com.atlush.entity.RolePermission;
import com.atlush.entity.UserRole;
import com.atlush.mapper.PermissionMapper;
import com.atlush.mapper.RoleMapper;
import com.atlush.mapper.RolePermissionMapper;
import com.atlush.mapper.UserRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Sa-Token 权限加载接口实现
 * 实现 StpInterface 接口，从数据库查询用户的角色和权限
 *
 * @author atlush
 */
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PermissionMapper permissionMapper;

    /**
     * 返回指定登录账号所拥有的角色标识集合
     *
     * @param loginId   账号id
     * @param loginType 账号类型
     * @return 角色标识集合
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long userId = Long.parseLong(loginId.toString());
        
        // 1. 查询用户的所有角色ID
        LambdaQueryWrapper<UserRole> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleMapper.selectList(userRoleWrapper);
        
        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 2. 根据角色ID查询角色标识
        List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
        
        LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.in(Role::getId, roleIds);
        List<Role> roles = roleMapper.selectList(roleWrapper);
        
        // 3. 返回角色标识集合
        return roles.stream()
                .map(Role::getRoleKey)
                .collect(Collectors.toList());
    }

    /**
     * 返回指定登录账号所拥有的权限标识集合
     *
     * @param loginId   账号id
     * @param loginType 账号类型
     * @return 权限标识集合
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        Long userId = Long.parseLong(loginId.toString());
        
        // 1. 查询用户的所有角色ID
        LambdaQueryWrapper<UserRole> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleMapper.selectList(userRoleWrapper);
        
        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 2. 根据角色ID查询角色权限关联
        List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
        
        LambdaQueryWrapper<RolePermission> rolePermWrapper = new LambdaQueryWrapper<>();
        rolePermWrapper.in(RolePermission::getRoleId, roleIds);
        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(rolePermWrapper);
        
        if (rolePermissions.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 3. 根据权限ID查询权限标识
        List<Long> permIds = rolePermissions.stream()
                .map(RolePermission::getPermId)
                .distinct()
                .collect(Collectors.toList());
        
        LambdaQueryWrapper<Permission> permWrapper = new LambdaQueryWrapper<>();
        permWrapper.in(Permission::getId, permIds);
        List<Permission> permissions = permissionMapper.selectList(permWrapper);
        
        // 4. 返回权限标识集合
        return permissions.stream()
                .map(Permission::getPermKey)
                .collect(Collectors.toList());
    }
}
