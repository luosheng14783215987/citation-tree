package com.atlush.controller;

import com.atlush.common.Result;
import com.atlush.entity.Paper;
import com.atlush.entity.vo.CitationTreeNodeVO;
import com.atlush.entity.vo.PaperUploadVO;
import com.atlush.service.PaperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 论文控制器
 *
 * @author atlush
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/papers")
@Tag(name = "论文管理", description = "论文上传、查询和引用树接口")
public class PaperController {

    private final PaperService paperService;
    
    /**
     * 上传论文PDF文件
     *
     * @param file PDF文件
     * @return 上传结果
     */
    @PostMapping("/upload")
    @Operation(summary = "上传论文PDF文件", description = "上传PDF文件，自动提取标题")
    public Result<PaperUploadVO> uploadPaper(
            @Parameter(description = "PDF文件", required = true)
            @RequestParam("file") MultipartFile file) {
        PaperUploadVO vo = paperService.uploadPaper(file);
        log.info("论文上传成功，ID: {}, 标题: {}", vo.getPaperId(), vo.getTitle());
        return Result.success("上传成功", vo);
    }
    
    /**
     * 解析论文引用树并保存
     *
     * @param id 论文ID
     * @return 解析的引文数量
     */
    @PostMapping("/{id}/parse")
    @Operation(summary = "解析论文引用树", description = "解析论文PDF文件，提取引文并保存到数据库")
    public Result<Integer> parsePaper(
            @Parameter(description = "论文ID", required = true)
            @PathVariable("id") Long id) {
        int citationCount = paperService.parsePaper(id);
        log.info("论文解析成功，ID: {}, 引文数量: {}", id, citationCount);
        return Result.success("解析成功", citationCount);
    }
    
    /**
     * 获取论文引用树
     *
     * @param id 论文ID
     * @return 引用树结构
     */
    @GetMapping("/{id}/tree")
    @Operation(summary = "获取论文引用树", description = "返回论文及其一级引用的树形结构，用于ECharts渲染")
    public Result<CitationTreeNodeVO> getCitationTree(
            @Parameter(description = "论文ID", required = true)
            @PathVariable("id") Long id) {
        CitationTreeNodeVO tree = paperService.getCitationTree(id);
        return Result.success(tree);
    }
    
    /**
     * 根据ID查询论文详情
     *
     * @param id 论文ID
     * @return 论文信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询论文详情", description = "根据ID查询论文详细信息")
    public Result<Paper> getPaperById(
            @Parameter(description = "论文ID", required = true)
            @PathVariable("id") Long id) {
        Paper paper = paperService.getPaperById(id);
        return Result.success(paper);
    }
    
    /**
     * 查询论文列表
     *
     * @return 论文列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询论文列表", description = "查询所有论文列表")
    public Result<List<Paper>> listPapers() {
        List<Paper> papers = paperService.list();
        return Result.success(papers);
    }
}
