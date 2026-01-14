package com.atlush.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 文件工具类
 *
 * @author atlush
 */
@Slf4j
public class FileUtil {
    
    /**
     * 计算文件的 SHA-256 哈希值
     *
     * @param file 文件
     * @return SHA-256 哈希值（十六进制字符串）
     */
    public static String calculateSha256(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
            byte[] hashBytes = digest.digest();
            return bytesToHex(hashBytes);
        } catch (IOException | NoSuchAlgorithmException e) {
            log.error("计算文件SHA-256哈希值失败", e);
            throw new RuntimeException("计算文件哈希值失败", e);
        }
    }
    
    /**
     * 计算 MultipartFile 的 SHA-256 哈希值
     *
     * @param multipartFile 上传的文件
     * @return SHA-256 哈希值（十六进制字符串）
     */
    public static String calculateSha256(MultipartFile multipartFile) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = multipartFile.getBytes();
            digest.update(bytes);
            byte[] hashBytes = digest.digest();
            return bytesToHex(hashBytes);
        } catch (IOException | NoSuchAlgorithmException e) {
            log.error("计算文件SHA-256哈希值失败", e);
            throw new RuntimeException("计算文件哈希值失败", e);
        }
    }
    
    /**
     * 将字节数组转换为十六进制字符串
     *
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
    
    /**
     * 保存文件到指定路径
     *
     * @param multipartFile 上传的文件
     * @param targetPath    目标路径
     * @return 保存后的文件路径
     * @throws IOException IO异常
     */
    public static String saveFile(MultipartFile multipartFile, String targetPath) throws IOException {
        // 确保目录存在
        Path path = Paths.get(targetPath);
        Files.createDirectories(path.getParent());
        
        // 保存文件
        File targetFile = new File(targetPath);
        multipartFile.transferTo(targetFile);
        
        log.info("文件保存成功: {}", targetPath);
        return targetPath;
    }
    
    /**
     * 确保目录存在，如果不存在则创建
     *
     * @param dirPath 目录路径
     */
    public static void ensureDirectoryExists(String dirPath) {
        try {
            Path path = Paths.get(dirPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.info("创建目录: {}", dirPath);
            }
        } catch (IOException e) {
            log.error("创建目录失败: {}", dirPath, e);
            throw new RuntimeException("创建目录失败", e);
        }
    }
    
    /**
     * 获取文件扩展名
     *
     * @param filename 文件名
     * @return 扩展名（不含点号）
     */
    public static String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }
}
