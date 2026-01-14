package com.atlush.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 引用树节点VO（用于前端ECharts渲染）
 *
 * @author atlush
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CitationTreeNodeVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 节点名称（论文标题或引文标题）
     */
    private String name;
    
    /**
     * 论文ID
     */
    private Long paperId;
    
    /**
     * 是否已解析：0-未解析，1-已解析
     */
    private Integer isResolved;
    
    /**
     * 原始引文文本（用于 tooltip 显示）
     */
    private String rawText;
    
    /**
     * 引用序号（在论文中的引用顺序）
     */
    private Integer citeOrder;
    
    /**
     * 子节点列表（引用的论文）
     */
    private List<CitationTreeNodeVO> children;
    
    /**
     * 添加子节点
     *
     * @param child 子节点
     */
    public void addChild(CitationTreeNodeVO child) {
        if (this.children == null) {
            this.children = new ArrayList<>();
        }
        this.children.add(child);
    }
    
    /**
     * 判断是否有子节点
     *
     * @return true-有子节点，false-无子节点
     */
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }
}
