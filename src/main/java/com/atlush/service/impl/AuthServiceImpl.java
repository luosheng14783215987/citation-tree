package com.atlush.service.impl;

import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import com.atlush.entity.Role;
import com.atlush.entity.User;
import com.atlush.entity.UserRole;
import com.atlush.entity.dto.LoginDTO;
import com.atlush.entity.dto.RegisterDTO;
import com.atlush.entity.vo.LoginVO;
import com.atlush.entity.vo.UserInfoVO;
import com.atlush.exception.BusinessException;
import com.atlush.exception.UnauthorizedException;
import com.atlush.mapper.RoleMapper;
import com.atlush.mapper.UserMapper;
import com.atlush.mapper.UserRoleMapper;
import com.atlush.service.AuthService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 认证服务实现类
 *
 * @author atlush
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl extends ServiceImpl<UserMapper, User> implements AuthService {

    private final BCryptPasswordEncoder passwordEncoder;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final StpInterface stpInterface;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(RegisterDTO registerDTO) {
        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, registerDTO.getUsername());
        User existingUser = getOne(wrapper);
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 2. 创建新用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        // 使用 BCrypt 加密密码
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname() != null ? registerDTO.getNickname() : registerDTO.getUsername());

        // 3. 保存用户
        boolean saved = this.save(user);
        if (!saved) {
            throw new BusinessException("注册失败，请重试");
        }

        // 4. 为新用户分配默认角色（user）
        assignDefaultRole(user.getId());

        log.info("用户注册成功，用户名: {}, ID: {}, 已分配默认角色: user", user.getUsername(), user.getId());
        return user;
    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 1. 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginDTO.getUsername());
        User user = getOne(wrapper);

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 2. 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 3. 登录（Sa-Token 会自动生成 Token）
        StpUtil.login(user.getId());

        // 4. 获取 Token 信息
        String tokenName = StpUtil.getTokenName();
        String tokenValue = StpUtil.getTokenValue();

        log.info("用户登录成功，用户名: {}, ID: {}", user.getUsername(), user.getId());

        return new LoginVO(tokenName, tokenValue);
    }

    @Override
    public void logout() {
        StpUtil.logout();
        log.info("用户注销成功，用户ID: {}", StpUtil.getLoginIdDefaultNull());
    }

    /**
     * 为新用户分配默认角色（user）
     *
     * @param userId 用户ID
     */
    private void assignDefaultRole(Long userId) {
        // 1. 查询 user 角色
        LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(Role::getRoleKey, "user");
        Role userRole = roleMapper.selectOne(roleWrapper);

        if (userRole == null) {
            log.error("未找到默认角色 'user'，用户ID: {}", userId);
            throw new BusinessException("系统配置错误：未找到默认角色");
        }

        // 2. 创建用户角色关联
        UserRole userRoleRelation = new UserRole();
        userRoleRelation.setUserId(userId);
        userRoleRelation.setRoleId(userRole.getId());
        userRoleRelation.setCreatedAt(LocalDateTime.now());

        // 3. 保存关联关系
        int insertResult = userRoleMapper.insert(userRoleRelation);
        if (insertResult <= 0) {
            log.error("分配默认角色失败，用户ID: {}, 角色ID: {}", userId, userRole.getId());
            throw new BusinessException("分配角色失败，请重试");
        }

        log.info("成功为用户分配默认角色，用户ID: {}, 角色ID: {}, 角色标识: {}", 
                userId, userRole.getId(), userRole.getRoleKey());
    }

    @Override
    public UserInfoVO getCurrentUserInfo() {
        // 1. 获取当前登录用户ID
        Long userId;
        try {
            userId = StpUtil.getLoginIdAsLong();
        } catch (Exception e) {
            throw new UnauthorizedException("用户未登录");
        }

        // 2. 查询用户信息
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 3. 获取用户角色列表
        List<String> roles = stpInterface.getRoleList(userId, StpUtil.getLoginType());

        // 4. 获取用户权限列表
        List<String> permissions = stpInterface.getPermissionList(userId, StpUtil.getLoginType());

        // 5. 构建返回VO
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setId(user.getId());
        userInfoVO.setUsername(user.getUsername());
        userInfoVO.setNickname(user.getNickname());
        userInfoVO.setAvatar(user.getAvatar());
        userInfoVO.setRoles(roles);
        userInfoVO.setPermissions(permissions);

        log.info("获取用户信息成功，用户ID: {}, 角色数量: {}, 权限数量: {}", 
                userId, roles.size(), permissions.size());

        return userInfoVO;
    }
}
