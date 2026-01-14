package com.atlush.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 论文实体类
 *
 * @author atlush
 */
@Data
@TableName("papers")
@Schema(description = "论文信息")
public class Paper {
    
    @TableId(type = IdType.AUTO)
    @Schema(description = "论文ID")
    private Long id;
    
    /**
     * 论文标题
     */
    @Schema(description = "论文标题", example = "A Brief Review of Hypernetwork")
    private String title;
    
    /**
     * DOI
     */
    @Schema(description = "DOI（数字对象标识符）", example = "10.1000/182")
    private String doi;
    
    /**
     * 文件路径
     */
    @Schema(description = "PDF文件存储路径")
    private String filePath;
    
    /**
     * 文件哈希值（用于去重）
     */
    @Schema(description = "文件SHA-256哈希值（用于去重）")
    private String fileHash;
    
    /**
     * 用户ID（论文所属用户）
     */
    @Schema(description = "用户ID")
    private Long userId;
    
    /**
     * 是否公开：0-私有，1-公开
     */
    @Schema(description = "是否公开：0-私有，1-公开")
    private Integer isPublic;
    
    /**
     * 逻辑删除标记：0-未删除，1-已删除
     */
    @TableLogic(value = "0", delval = "1")
    @Schema(description = "逻辑删除标记", hidden = true)
    private Integer isDeleted;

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
