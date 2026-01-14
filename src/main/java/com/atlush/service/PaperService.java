package com.atlush.service;

import com.atlush.entity.Paper;
import com.atlush.entity.vo.CitationTreeNodeVO;
import com.atlush.entity.vo.PaperUploadVO;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 论文服务接口
 *
 * @author atlush
 */
public interface PaperService extends IService<Paper> {
    
    /**
     * 上传论文PDF文件
     *
     * @param file PDF文件
     * @return 论文上传响应VO
     */
    PaperUploadVO uploadPaper(MultipartFile file);
    
    /**
     * 解析论文引用树并保存
     *
     * @param paperId 论文ID
     * @return 解析的引文数量
     */
    int parsePaper(Long paperId);
    
    /**
     * 根据文件哈希值查找论文（用于去重）
     *
     * @param fileHash 文件哈希值
     * @return 论文实体，如果不存在返回null
     */
    Paper findByFileHash(String fileHash);
    
    /**
     * 获取论文引用树
     *
     * @param paperId 论文ID
     * @return 引用树节点VO
     */
    CitationTreeNodeVO getCitationTree(Long paperId);
    
    /**
     * 根据ID查询论文详情
     *
     * @param id 论文ID
     * @return 论文实体
     */
    Paper getPaperById(Long id);
    
    /**
     * 查询论文列表（根据用户权限过滤）
     * 普通用户：只能查看自己的论文和公开论文
     * 管理员：可以查看所有论文
     *
     * @return 论文列表
     */
    @Override
    List<Paper> list();
}
