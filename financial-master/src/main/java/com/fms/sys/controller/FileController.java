package com.fms.sys.controller;

import com.fms.common.vo.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/common")
public class FileController {

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            return Result.fail("请选择文件");
        }

        // 检查文件大小，限制为10MB
        long maxSize = 10 * 1024 * 1024; // 10MB
        if (file.getSize() > maxSize) {
            return Result.fail("文件大小不能超过10MB");
        }

        try {
            // 使用绝对路径，确保无论从哪个目录启动都能找到图片
            String projectPath = System.getProperty("user.dir");
            String uploadDir = projectPath + "/upload/";
            
            // 如果当前目录没有upload文件夹，使用上级目录的upload
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                uploadDir = projectPath + "/../upload/";
                dir = new File(uploadDir);
            }
            
            // 如果目录不存在则创建
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 获取原始文件名
            String originalFilename = file.getOriginalFilename();
            // 获取文件后缀名
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            // 使用UUID生成新文件名
            String newFileName = UUID.randomUUID().toString().replace("-", "") + suffix;

            // 保存文件
            File dest = new File(uploadDir + newFileName);
            file.transferTo(dest);

            // 返回文件的可访问路径
            // 获取访问的基础地址
            String scheme = request.getScheme();
            String serverName = request.getServerName();
            int serverPort = request.getServerPort();
            // 如: http://localhost:9999/upload/xxx.jpg
            String url = scheme + "://" + serverName + ":" + serverPort + "/upload/" + newFileName;

            return Result.success(url, "上传成功");
        } catch (IOException e) {
            e.printStackTrace();
            return Result.fail("文件上传失败: " + e.getMessage());
        }
    }
}
