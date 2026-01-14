package com.atlush.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 引文实体类
 *
 * @author atlush
 */
@Data
@TableName("citations")
@Schema(description = "引文信息")
public class Citation {
    
    @TableId(type = IdType.AUTO)
    @Schema(description = "引文ID")
    private Long id;
    
    /**
     * 所属论文ID（逻辑关联 papers.id）
     */
    @Schema(description = "所属论文ID")
    private Long paperId;
    
    /**
     * 原始引文文本
     */
    @Schema(description = "原始引文文本")
    private String rawText;
    
    /**
     * 解析后的标题
     */
    @Schema(description = "解析后的标题")
    private String parsedTitle;
    
    /**
     * 目标论文ID（逻辑关联被引用的 papers.id）
     */
    @Schema(description = "目标论文ID（已解析的引文关联的论文ID）")
    private Long targetPaperId;
    
    /**
     * 是否已解析：0-未解析，1-已解析
     */
    @Schema(description = "是否已解析：0-未解析，1-已解析")
    private Integer isResolved;
    
    /**
     * 引用序号（在论文中的引用顺序）
     */
    @Schema(description = "引用序号（在论文中的引用顺序）")
    private Integer citeOrder;
    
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
