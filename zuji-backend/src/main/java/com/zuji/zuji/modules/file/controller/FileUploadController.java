package com.zuji.zuji.modules.file.controller;

import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.config.properties.UploadProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Tag(name = "04-文件")
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileUploadController {

    private final UploadProperties props;

    @Operation(summary = "上传图片，返回可访问 URL")
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file,
                                              HttpServletRequest req) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        String orig = file.getOriginalFilename() == null ? "img.jpg" : file.getOriginalFilename();
        String ext = orig.contains(".") ? orig.substring(orig.lastIndexOf(".")) : ".jpg";

        // 按 yyyy/MM 分桶
        String subDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String filename = UUID.randomUUID().toString().replace("-", "") + ext;

        Path dir = Paths.get(props.getDir(), subDir);
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(filename);
            file.transferTo(target.toFile());

            // 拼绝对 URL（http://host:port/files/2026/05/xxx.jpg）
            String relative = props.getUrlPrefix() + "/" + subDir + "/" + filename;
            String base = (props.getBaseUrl() != null && !props.getBaseUrl().isEmpty())
                    ? props.getBaseUrl()
                    : req.getScheme() + "://" + req.getServerName() + ":" + req.getServerPort();
            String fullUrl = base + relative;

            Map<String, String> resp = new HashMap<>();
            resp.put("url", fullUrl);
            resp.put("path", relative);
            return Result.success(resp);
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new BusinessException("文件保存失败：" + e.getMessage());
        }
    }
}
