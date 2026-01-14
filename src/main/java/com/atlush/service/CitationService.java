package com.atlush.service;

import com.atlush.entity.Citation;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 引文服务接口
 *
 * @author atlush
 */
public interface CitationService extends IService<Citation> {
    
    /**
     * 根据论文ID查询引文列表
     *
     * @param paperId 论文ID
     * @return 引文列表
     */
    List<Citation> listByPaperId(Long paperId);
    
    /**
     * 批量保存引文
     *
     * @param citations 引文列表
     * @return 是否保存成功
     */
    boolean saveBatchCitations(List<Citation> citations);
}
