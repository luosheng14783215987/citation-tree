package com.atlush.mapper;

import com.atlush.entity.Citation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 引文 Mapper 接口
 */
@Mapper
public interface CitationMapper extends BaseMapper<Citation> {
}
