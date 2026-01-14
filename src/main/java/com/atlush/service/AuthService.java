package com.atlush.service;

import com.atlush.entity.User;
import com.atlush.entity.dto.LoginDTO;
import com.atlush.entity.dto.RegisterDTO;
import com.atlush.entity.vo.LoginVO;

/**
 * 认证服务接口
 *
 * @author atlush
 */
public interface AuthService {

    /**
     * 用户注册
     *
     * @param registerDTO 注册信息
     * @return 注册成功的用户信息
     */
    User register(RegisterDTO registerDTO);

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 登录响应（包含Token）
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 用户注销
     */
    void logout();
    
    /**
     * 获取当前登录用户信息（包含角色和权限）
     *
     * @return 用户信息VO
     */
    com.atlush.entity.vo.UserInfoVO getCurrentUserInfo();
}
