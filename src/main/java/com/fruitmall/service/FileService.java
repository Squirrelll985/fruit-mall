package com.fruitmall.service;

import com.fruitmall.common.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** 商品图片上传。存到应用目录下的 uploads 文件夹，数据库里只留访问路径 */
@Service
public class FileService {

    private static final Set<String> ALLOWED = Set.of("jpg", "jpeg", "png", "webp");
    private static final long MAX_SIZE = 5 * 1024 * 1024L;

    @Value("${mall.upload-path:./uploads/}")
    private String uploadPath;

    public String saveImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(400, "请选择要上传的图片");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BizException(400, "图片不能超过 5MB");
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        int dot = original.lastIndexOf('.');
        String ext = dot < 0 ? "" : original.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED.contains(ext)) {
            throw new BizException(400, "只支持 jpg、png、webp 格式的图片");
        }
        File dir = new File(uploadPath);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException("上传目录创建失败：" + dir.getAbsolutePath());
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        try {
            file.transferTo(new File(dir, fileName).getAbsoluteFile());
        } catch (IOException e) {
            throw new BizException("图片保存失败，请重试");
        }
        return "/uploads/" + fileName;
    }
}
