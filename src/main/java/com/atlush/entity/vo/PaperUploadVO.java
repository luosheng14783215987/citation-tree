package com.atlush.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 论文上传响应VO
 *
 * @author atlush
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaperUploadVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 论文ID
     */
    private Long paperId;
    
    /**
     * 论文标题
     */
    private String title;
    
    /**
     * 文件路径
     */
    private String filePath;
    
    /**
     * 文件哈希值
     */
    private String fileHash;
    
    /**
     * 提取的引文数量
     */
    private Integer citationCount;
}
