package com.parking.controller;

import com.parking.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传控制器
 * 处理文件上传，保存到本地磁盘
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 文件上传根路径 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 文件上传
     * 自动创建上传目录，按日期分目录存储
     * 返回文件的访问路径
     */
    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        try {
            // 按日期创建子目录，如 2024/03/19/
            String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            String dirPath = uploadPath + datePath;
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs(); // 自动创建目录
            }

            // 生成唯一文件名：UUID + 原始文件扩展名
            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFilename = UUID.randomUUID().toString().replace("-", "") + ext;

            // 保存文件到本地磁盘
            String filePath = dirPath + "/" + newFilename;
            file.transferTo(new File(filePath));

            // 返回文件访问路径（相对路径，供前端拼接使用）
            String accessPath = "/uploads/" + datePath + "/" + newFilename;

            Map<String, String> data = new HashMap<>();
            data.put("url", accessPath);
            data.put("filename", originalFilename);

            return Result.success("上传成功", data);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
}
