package com.atlush.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 用户信息VO（包含角色和权限）
 *
 * @author atlush
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户信息（包含角色和权限）")
public class UserInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long id;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 昵称
     */
    @Schema(description = "昵称")
    private String nickname;

    /**
     * 头像URL
     */
    @Schema(description = "头像URL")
    private String avatar;

    /**
     * 角色列表
     */
    @Schema(description = "角色标识列表")
    private List<String> roles;

    /**
     * 权限列表
     */
    @Schema(description = "权限标识列表")
    private List<String> permissions;
}
