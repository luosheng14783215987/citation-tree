package com.atlush.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.atlush.common.Constants;
import com.atlush.config.FileConfig;
import com.atlush.entity.Citation;
import com.atlush.entity.Paper;
import com.atlush.entity.vo.CitationTreeNodeVO;
import com.atlush.entity.vo.PaperUploadVO;
import com.atlush.exception.BusinessException;
import com.atlush.exception.UnauthorizedException;
import com.atlush.mapper.PaperMapper;
import com.atlush.service.CitationService;
import com.atlush.service.PaperService;
import com.atlush.service.PdfParseService;
import com.atlush.util.FileUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 论文服务实现类
 *
 * @author atlush
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class PaperServiceImpl extends ServiceImpl<PaperMapper, Paper> implements PaperService {

    private final FileConfig fileConfig;

    private final PdfParseService pdfParseService;

    private final CitationService citationService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaperUploadVO uploadPaper(MultipartFile file) {
        // 1. 获取当前登录用户ID
        Long currentUserId = getCurrentUserId();
        
        // 2. 验证文件
        validateFile(file);
        
        // 3. 计算文件哈希值
        String fileHash = FileUtil.calculateSha256(file);
        log.info("文件哈希值: {}, 用户ID: {}", fileHash, currentUserId);
        
        // 4. 检查是否已存在（去重，仅检查当前用户的文件）
        Paper existingPaper = findByFileHashAndUserId(fileHash, currentUserId);
        if (existingPaper != null) {
            log.warn("文件已存在，论文ID: {}, 文件哈希: {}, 用户ID: {}", existingPaper.getId(), fileHash, currentUserId);
            throw new BusinessException("文件已存在，请勿重复上传");
        }
        
        // 5. 保存文件（按用户ID物理隔离）
        String fileName = generateFileName(file.getOriginalFilename(), fileHash);
        String filePath = buildFilePath(fileName, currentUserId);
        FileUtil.ensureDirectoryExists(new File(filePath).getParent());
        
        try {
            FileUtil.saveFile(file, filePath);
        } catch (Exception e) {
            log.error("保存文件失败", e);
            throw new BusinessException("保存文件失败: " + e.getMessage());
        }
        
        // 6. 解析PDF，提取标题
        File savedFile = new File(filePath);
        String title = pdfParseService.extractTitle(savedFile);
        if (title == null || title.isEmpty()) {
            // 如果提取标题失败，使用文件名
            title = file.getOriginalFilename();
            if (title == null || title.isEmpty()) {
                title = "未命名论文";
            }
        }
        
        // 7. 创建论文实体并保存
        Paper paper = new Paper();
        paper.setTitle(title);
        paper.setFilePath(filePath);
        paper.setFileHash(fileHash);
        paper.setUserId(currentUserId); // 自动填充用户ID
        paper.setIsPublic(Constants.PaperPublicStatus.PRIVATE); // 默认私有
        // createdAt 和 updatedAt 由 MyBatis-Plus 自动填充，无需手动设置
        
        boolean saved = save(paper);
        if (!saved) {
            throw new BusinessException("保存论文信息失败");
        }
        
        log.info("论文保存成功，ID: {}, 标题: {}, 用户ID: {}", paper.getId(), paper.getTitle(), currentUserId);
        
        // 8. 构建返回VO（不包含引文数量，因为此时还未解析）
        PaperUploadVO vo = new PaperUploadVO();
        vo.setPaperId(paper.getId());
        vo.setTitle(paper.getTitle());
        vo.setFilePath(paper.getFilePath());
        vo.setFileHash(paper.getFileHash());
        vo.setCitationCount(0); // 上传时引文数量为0，需要调用解析接口
        
        return vo;
    }
    
    @Override
    public Paper findByFileHash(String fileHash) {
        LambdaQueryWrapper<Paper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Paper::getFileHash, fileHash);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }
    
    @Override
    public CitationTreeNodeVO getCitationTree(Long paperId) {
        // 1. 查询论文
        Paper paper = getById(paperId);
        
        // 2. 权限校验
        checkPaperAccess(paper);
        
        // 3. 构建根节点
        CitationTreeNodeVO rootNode = new CitationTreeNodeVO();
        rootNode.setName(paper.getTitle());
        rootNode.setPaperId(paper.getId());
        rootNode.setIsResolved(Constants.ResolvedStatus.RESOLVED); // 根节点是已解析的论文
        rootNode.setRawText(null); // 根节点没有原始引文文本
        
        // 4. 查询该论文的所有引文
        List<Citation> citations = citationService.listByPaperId(paperId);
        
        if (citations.isEmpty()) {
            // 如果没有引文，返回只有根节点的树
            return rootNode;
        }
        
        // 5. 获取所有已解析的引文（有targetPaperId的）
        List<Long> targetPaperIds = citations.stream()
                .map(Citation::getTargetPaperId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        // 6. 批量查询被引用的论文
        Map<Long, Paper> paperMap = new HashMap<>();
        if (!targetPaperIds.isEmpty()) {
            List<Paper> targetPapers = listByIds(targetPaperIds);
            paperMap = targetPapers.stream()
                    .collect(Collectors.toMap(Paper::getId, p -> p));
        }
        
        // 7. 构建子节点（封装所有引文）
        List<CitationTreeNodeVO> children = new ArrayList<>();
        for (Citation citation : citations) {
            CitationTreeNodeVO childNode = new CitationTreeNodeVO();
            
            // 设置原始引文文本（用于 tooltip 显示）
            childNode.setRawText(citation.getRawText());
            
            // 设置引用序号
            childNode.setCiteOrder(citation.getCiteOrder());
            
            // 根据是否有targetPaperId判断是否解析
            Integer resolvedStatus = Constants.ResolvedStatus.fromTargetPaperId(citation.getTargetPaperId());
            childNode.setIsResolved(resolvedStatus);
            
            // 直接使用原始引文文本作为节点名称，前端会处理长文本省略
            String rawText = citation.getRawText();
            if (rawText == null || rawText.isEmpty()) {
                rawText = "未知引文";
            }
            childNode.setName(rawText);
            
            // 如果已解析，设置目标论文ID
            if (Constants.ResolvedStatus.isResolved(resolvedStatus)) {
                Long targetPaperId = citation.getTargetPaperId();
                Paper targetPaper = paperMap.get(targetPaperId);
                if (targetPaper != null) {
                    childNode.setPaperId(targetPaper.getId());
                }
            }
            
            // 一级引用不包含子节点（children为null或空列表）
            children.add(childNode);
        }
        
        rootNode.setChildren(children);
        
        log.info("获取引用树成功，论文ID: {}, 引文数量: {}, 已解析: {}, 未解析: {}", 
                paperId, 
                children.size(),
                children.stream().filter(c -> Constants.ResolvedStatus.isResolved(c.getIsResolved())).count(),
                children.stream().filter(c -> Constants.ResolvedStatus.isUnresolved(c.getIsResolved())).count());
        
        return rootNode;
    }
    
    @Override
    public Paper getPaperById(Long id) {
        // 1. 查询论文
        Paper paper = getById(id);
        
        // 2. 权限校验
        checkPaperAccess(paper);
        
        return paper;
    }
    
    /**
     * 查询论文列表（根据用户权限过滤）
     * 普通用户：只能查看自己的论文和公开论文
     * 管理员：可以查看所有论文
     *
     * @return 论文列表
     */
    @Override
    public List<Paper> list() {
        // 1. 获取当前登录用户ID
        Long currentUserId = getCurrentUserId();
        
        // 2. 构建查询条件
        LambdaQueryWrapper<Paper> wrapper = new LambdaQueryWrapper<>();
        
        // 如果是管理员，可以查看所有论文
        if (isAdmin()) {
            // 管理员可以查看所有论文（包括私有和公开的）
            // 不添加额外的过滤条件
        } else {
            // 普通用户：只能查看自己的论文或公开论文
            wrapper.and(w -> w.eq(Paper::getUserId, currentUserId)
                    .or()
                    .eq(Paper::getIsPublic, Constants.PaperPublicStatus.PUBLIC));
        }
        
        // 按创建时间倒序排列
        wrapper.orderByDesc(Paper::getCreatedAt);
        
        return baseMapper.selectList(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int parsePaper(Long paperId) {
        // 1. 获取当前登录用户ID
        Long currentUserId = getCurrentUserId();
        
        // 2. 查询论文
        Paper paper = getById(paperId);
        if (paper == null) {
            throw new BusinessException("论文不存在");
        }
        
        // 3. 权限校验：只能解析自己的论文
        if (!isAdmin() && !currentUserId.equals(paper.getUserId())) {
            throw new UnauthorizedException(com.atlush.common.ResultCode.FORBIDDEN, "无权解析该论文");
        }
        
        // 4. 检查是否已经解析过（如果已有引文，先删除旧的）
        List<Citation> existingCitations = citationService.listByPaperId(paperId);
        if (!existingCitations.isEmpty()) {
            log.info("论文已有引文，将重新解析，论文ID: {}, 现有引文数量: {}", paperId, existingCitations.size());
            // 批量删除旧的引文（逻辑删除）
            List<Long> citationIds = existingCitations.stream()
                    .map(Citation::getId)
                    .collect(Collectors.toList());
            citationService.removeByIds(citationIds);
        }
        
        // 5. 读取PDF文件
        File pdfFile = new File(paper.getFilePath());
        if (!pdfFile.exists()) {
            throw new BusinessException("论文文件不存在");
        }
        
        // 6. 解析引文并保存
        int citationCount = 0;
        try {
            List<Citation> citations = pdfParseService.parseCitations(pdfFile, paper);
            if (!citations.isEmpty()) {
                citationService.saveBatchCitations(citations);
                citationCount = citations.size();
                log.info("解析引文成功，论文ID: {}, 引文数量: {}", paperId, citationCount);
            } else {
                log.warn("未解析到引文，论文ID: {}", paperId);
            }
        } catch (Exception e) {
            log.error("解析引文失败，论文ID: {}", paperId, e);
            throw new BusinessException("解析引文失败: " + e.getMessage());
        }
        
        return citationCount;
    }

    /**
     * 根据文件哈希值和用户ID查找论文（用于去重）
     *
     * @param fileHash 文件哈希值
     * @param userId   用户ID
     * @return 论文实体，如果不存在返回null
     */
    private Paper findByFileHashAndUserId(String fileHash, Long userId) {
        LambdaQueryWrapper<Paper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Paper::getFileHash, fileHash);
        wrapper.eq(Paper::getUserId, userId);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    /**
     * 获取当前登录用户ID
     *
     * @return 当前登录用户ID
     * @throws UnauthorizedException 如果用户未登录
     */
    private Long getCurrentUserId() {
        try {
            return StpUtil.getLoginIdAsLong();
        } catch (Exception e) {
            throw new UnauthorizedException("用户未登录");
        }
    }

    /**
     * 判断当前用户是否为管理员
     *
     * @return true-管理员，false-普通用户
     */
    private boolean isAdmin() {
        try {
            return StpUtil.hasRole("admin");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 检查论文访问权限
     * 普通用户只能访问自己的论文或公开论文，管理员可以访问所有论文
     *
     * @param paper 论文实体
     * @throws UnauthorizedException 如果无权访问该论文
     */
    private void checkPaperAccess(Paper paper) {
        if (paper == null) {
            throw new BusinessException("论文不存在");
        }

        // 管理员可以访问所有论文
        if (isAdmin()) {
            return;
        }

        // 普通用户只能访问自己的论文或公开论文
        Long currentUserId = getCurrentUserId();
        boolean isOwner = currentUserId.equals(paper.getUserId());
        boolean isPublic = Constants.PaperPublicStatus.isPublic(paper.getIsPublic());
        
        if (!isOwner && !isPublic) {
            throw new UnauthorizedException(com.atlush.common.ResultCode.FORBIDDEN, "无权访问该论文");
        }
    }
    
    /**
     * 验证文件
     *
     * @param file 上传的文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new BusinessException("文件名不能为空");
        }
        
        String extension = FileUtil.getFileExtension(originalFilename);
        if (!"pdf".equalsIgnoreCase(extension)) {
            throw new BusinessException("只支持PDF文件");
        }
        
        // 检查文件大小（100MB限制）
        long maxSize = 100 * 1024 * 1024; // 100MB
        if (file.getSize() > maxSize) {
            throw new BusinessException("文件大小不能超过100MB");
        }
    }
    
    /**
     * 生成文件名（使用哈希值确保唯一性）
     *
     * @param originalFilename 原始文件名
     * @param fileHash         文件哈希值
     * @return 生成的文件名
     */
    private String generateFileName(String originalFilename, String fileHash) {
        String extension = FileUtil.getFileExtension(originalFilename);
        // 使用哈希值的前16位 + 原始文件名（去除扩展名）的前20个字符
        String namePrefix = originalFilename != null
                ? originalFilename.substring(0, Math.min(20, originalFilename.lastIndexOf('.')))
                : "paper";
        // 清理文件名中的非法字符
        namePrefix = namePrefix.replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5_-]", "_");
        return String.format("%s_%s.%s", namePrefix, fileHash.substring(0, 16), extension);
    }
    
    /**
     * 构建文件完整路径（按用户ID物理隔离）
     *
     * @param fileName 文件名
     * @param userId   用户ID
     * @return 完整文件路径
     */
    private String buildFilePath(String fileName, Long userId) {
        String uploadPath = fileConfig.getUploadPath();
        // 按用户ID创建子文件夹：/data/papers/{userId}/{fileHash}.pdf
        String userFolder = userId.toString();
        
        // 如果路径不是绝对路径，则相对于项目根目录
        if (!new File(uploadPath).isAbsolute()) {
            String projectRoot = System.getProperty("user.dir");
            return projectRoot + File.separator + uploadPath + File.separator + userFolder + File.separator + fileName;
        }
        return uploadPath + File.separator + userFolder + File.separator + fileName;
    }
}
