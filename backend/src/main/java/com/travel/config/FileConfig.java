package com.travel.config;

import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileConfig {
    
    // 文件上传根目录
    public static final String UPLOAD_ROOT_DIR = System.getProperty("user.dir") + File.separator + "uploads";
    
    // 图片上传目录
    public static final String IMAGE_UPLOAD_DIR = UPLOAD_ROOT_DIR + File.separator + "images";
    
    // 确保上传目录存在
    static {
        try {
            Path uploadPath = Paths.get(IMAGE_UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                System.out.println("创建上传目录: " + IMAGE_UPLOAD_DIR);
            }
        } catch (Exception e) {
            System.err.println("创建上传目录失败: " + e.getMessage());
        }
    }
    
    // 获取图片访问URL
    public static String getImageUrl(String filename) {
        return "/api/files/images/" + filename;
    }
    
    // 获取图片文件路径
    public static String getImagePath(String filename) {
        return IMAGE_UPLOAD_DIR + File.separator + filename;
    }
}
