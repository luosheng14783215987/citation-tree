package com.atlush.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限实体类
 *
 * @author atlush
 */
@Data
@TableName("permissions")
@Schema(description = "权限信息")
public class Permission {

    @TableId(type = IdType.AUTO)
    @Schema(description = "权限ID")
    private Long id;

    /**
     * 权限标识（如：paper:upload, paper:delete）
     */
    @Schema(description = "权限标识", example = "paper:upload")
    private String permKey;

    /**
     * 权限名称
     */
    @Schema(description = "权限名称", example = "论文上传")
    private String permName;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
