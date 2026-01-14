package com.atlush.service.impl;

import com.atlush.entity.Citation;
import com.atlush.mapper.CitationMapper;
import com.atlush.service.CitationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 引文服务实现类
 *
 * @author atlush
 */
@Service
public class CitationServiceImpl extends ServiceImpl<CitationMapper, Citation> implements CitationService {
    
    @Override
    public List<Citation> listByPaperId(Long paperId) {
        LambdaQueryWrapper<Citation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Citation::getPaperId, paperId);
        // 优先按引用序号排序，如果序号为空则按ID排序
        wrapper.orderByAsc(Citation::getCiteOrder);
        wrapper.orderByAsc(Citation::getId);
        return list(wrapper);
    }
    
    @Override
    public boolean saveBatchCitations(List<Citation> citations) {
        if (citations == null || citations.isEmpty()) {
            return true;
        }
        
        // createdAt 和 updatedAt 由 MyBatis-Plus 自动填充，无需手动设置
        
        return saveBatch(citations);
    }
}
