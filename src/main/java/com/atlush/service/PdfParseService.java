package com.atlush.service;

import com.atlush.entity.Citation;
import com.atlush.entity.Paper;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PDF 解析服务
 *
 * @author atlush
 */
@Slf4j
@Service
public class PdfParseService {
    
    /**
     * References 关键字模式（不区分大小写）
     */
    private static final Pattern REFERENCES_PATTERN = Pattern.compile(
            "(?i)(?:references|bibliography|works\\s+cited|literature)",
            Pattern.CASE_INSENSITIVE
    );
    
    /**
     * 引文行模式（匹配常见的引文格式）
     * 例如：[1] Author, Title, Journal, Year
     * 或：1. Author, Title, Journal, Year
     */
    private static final Pattern CITATION_PATTERN = Pattern.compile(
            "^\\s*(?:\\[?\\d+\\]?|\\(\\d+\\)|\\d+\\.)\\s+(.+)$",
            Pattern.MULTILINE
    );
    
    /**
     * 提取论文标题（从PDF第一页）
     *
     * @param pdfFile PDF文件
     * @return 论文标题，如果提取失败返回null
     */
    public String extractTitle(File pdfFile) {
        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(1);
            stripper.setEndPage(1);
            String firstPageText = stripper.getText(document);
            
            // 尝试提取标题（通常是第一页的前几行，且长度适中）
            String[] lines = firstPageText.split("\\r?\\n");
            for (String line : lines) {
                line = line.trim();
                // 标题通常长度在10-200字符之间，且不包含特殊标记
                if (line.length() >= 10 && line.length() <= 200
                        && !line.matches(".*\\d{4}.*") // 不包含年份
                        && !line.toLowerCase().contains("abstract")
                        && !line.toLowerCase().contains("keywords")) {
                    return line;
                }
            }
            
            // 如果没找到合适的标题，返回第一行非空内容
            for (String line : lines) {
                line = line.trim();
                if (!line.isEmpty() && line.length() > 5) {
                    return line;
                }
            }
            
            return null;
        } catch (IOException e) {
            log.error("提取论文标题失败", e);
            return null;
        }
    }
    
    /**
     * 解析PDF文件，提取引文列表
     *
     * @param pdfFile PDF文件
     * @param paper   论文实体
     * @return 引文列表
     */
    public List<Citation> parseCitations(File pdfFile, Paper paper) {
        List<Citation> citations = new ArrayList<>();
        
        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String fullText = stripper.getText(document);
            
            // 查找 References 部分
            String referencesSection = extractReferencesSection(fullText);
            if (referencesSection == null || referencesSection.isEmpty()) {
                log.warn("未找到 References 部分，论文ID: {}", paper.getId());
                return citations;
            }
            
            // 提取引文
            List<String> citationTexts = extractCitationTexts(referencesSection);
            log.info("从论文 {} 中提取到 {} 条引文", paper.getId(), citationTexts.size());
            
            // 转换为 Citation 实体
            for (int i = 0; i < citationTexts.size(); i++) {
                String rawText = citationTexts.get(i);
                Citation citation = new Citation();
                citation.setPaperId(paper.getId());
                citation.setRawText(rawText.trim());
                citation.setParsedTitle(extractTitleFromCitation(rawText));
                citation.setIsResolved(0); // 默认未解析
                citation.setCiteOrder(i + 1); // 设置引用序号（从1开始）
                citations.add(citation);
            }
            
        } catch (IOException e) {
            log.error("解析PDF文件失败，论文ID: {}", paper.getId(), e);
            throw new RuntimeException("解析PDF文件失败", e);
        }
        
        return citations;
    }
    
    /**
     * 从完整文本中提取 References 部分
     *
     * @param fullText 完整文本
     * @return References 部分的文本
     */
    private String extractReferencesSection(String fullText) {
        Matcher matcher = REFERENCES_PATTERN.matcher(fullText);
        if (!matcher.find()) {
            return null;
        }
        
        int startIndex = matcher.end();
        // 提取从 References 开始到文档末尾的内容
        String referencesSection = fullText.substring(startIndex);
        
        // 清理文本：移除多余空白
        referencesSection = referencesSection.replaceAll("\\r\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
        
        return referencesSection;
    }
    
    /**
     * 从 References 部分提取引文文本列表
     *
     * @param referencesSection References 部分文本
     * @return 引文文本列表
     */
    private List<String> extractCitationTexts(String referencesSection) {
        List<String> citations = new ArrayList<>();
        Matcher matcher = CITATION_PATTERN.matcher(referencesSection);
        
        int lastEnd = 0;
        StringBuilder currentCitation = new StringBuilder();
        
        while (matcher.find()) {
            int currentStart = matcher.start();
            
            // 如果找到新的引文开始，保存之前的引文
            if (currentStart > lastEnd && currentCitation.length() > 0) {
                String citation = currentCitation.toString().trim();
                if (!citation.isEmpty()) {
                    citations.add(citation);
                }
                currentCitation = new StringBuilder();
            }
            
            // 添加当前引文内容
            String citationLine = matcher.group(1).trim();
            if (currentCitation.length() > 0) {
                currentCitation.append(" ");
            }
            currentCitation.append(citationLine);
            
            lastEnd = matcher.end();
        }
        
        // 添加最后一条引文
        if (currentCitation.length() > 0) {
            String citation = currentCitation.toString().trim();
            if (!citation.isEmpty()) {
                citations.add(citation);
            }
        }
        
        // 如果没有匹配到标准格式，尝试按行分割（每行一条引文）
        if (citations.isEmpty()) {
            String[] lines = referencesSection.split("\\r?\\n");
            for (String line : lines) {
                line = line.trim();
                // 跳过空行和过短的行
                if (line.length() > 10 && !line.matches("^\\s*$")) {
                    citations.add(line);
                }
            }
        }
        
        return citations;
    }
    
    /**
     * 从引文文本中提取标题（简单实现）
     * 通常引文格式为：Author, Title, Journal, Year
     * 这里尝试提取引号内的内容或逗号分隔的第二部分作为标题
     *
     * @param citationText 引文文本
     * @return 提取的标题，如果提取失败返回null
     */
    private String extractTitleFromCitation(String citationText) {
        if (citationText == null || citationText.isEmpty()) {
            return null;
        }
        
        // 尝试提取引号内的内容
        Pattern quotedPattern = Pattern.compile("\"([^\"]+)\"");
        Matcher quotedMatcher = quotedPattern.matcher(citationText);
        if (quotedMatcher.find()) {
            return quotedMatcher.group(1).trim();
        }
        
        // 尝试提取斜体内容（PDF中标题通常是斜体）
        Pattern italicPattern = Pattern.compile("_([^_]+)_");
        Matcher italicMatcher = italicPattern.matcher(citationText);
        if (italicMatcher.find()) {
            return italicMatcher.group(1).trim();
        }
        
        // 如果都没有，尝试按逗号分割，取第二部分（通常是标题）
        String[] parts = citationText.split(",");
        if (parts.length >= 2) {
            String potentialTitle = parts[1].trim();
            // 如果第二部分长度合理，且不包含年份，可能是标题
            if (potentialTitle.length() > 5 && potentialTitle.length() < 200
                    && !potentialTitle.matches(".*\\d{4}.*")) {
                return potentialTitle;
            }
        }
        
        return null;
    }
}
