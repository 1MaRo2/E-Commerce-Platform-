package com.micromart.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import com.micromart.config.CloudinaryConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileUploadService {

    private final Cloudinary cloudinary;
    private final CloudinaryConfig cloudinaryConfig;

    @Value("${cloudinary.cloud-name}")
    private String cloudName;

    public String uploadImage(MultipartFile file, String resourceType) throws IOException {
        @SuppressWarnings("unchecked")
        Map<String, Object> uploadResult = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                        "folder", cloudinaryConfig.getFolder() + "/" + resourceType,
                        "public_id", UUID.randomUUID().toString(),
                        "transformation", new Transformation[] {
                                new Transformation().quality("auto").fetchFormat("auto")
                        }
                )
        );

        String url = (String) uploadResult.get("secure_url");
        log.info("Image uploaded: {} for resource: {}", url, resourceType);
        return url;
    }

    public String uploadProductImage(MultipartFile file) throws IOException {
        return uploadImage(file, "products");
    }

    public String uploadUserAvatar(MultipartFile file) throws IOException {
        return uploadImage(file, "avatars");
    }

    public boolean deleteImage(String url) {
        try {
            String publicId = extractPublicId(url);
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            return true;
        } catch (Exception e) {
            log.error("Failed to delete image: {}", url, e);
            return false;
        }
    }

    private String extractPublicId(String url) {
        String prefix = "https://res.cloudinary.com/" + cloudName + "/image/upload/";
        if (!url.startsWith(prefix)) {
            throw new IllegalArgumentException("Invalid Cloudinary URL");
        }
        String withoutPrefix = url.substring(prefix.length());
        int lastDot = withoutPrefix.lastIndexOf('.');
        return withoutPrefix.substring(0, lastDot > 0 ? lastDot : withoutPrefix.length());
    }
}
