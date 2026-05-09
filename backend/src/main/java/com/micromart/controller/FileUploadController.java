package com.micromart.controller;

import com.micromart.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @PostMapping("/product-image")
    public ResponseEntity<Map<String, String>> uploadProductImage(
            @RequestParam("file") MultipartFile file) throws IOException {
        String url = fileUploadService.uploadProductImage(file);
        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/avatar")
    public ResponseEntity<Map<String, String>> uploadAvatar(
            @RequestParam("file") MultipartFile file) throws IOException {
        String url = fileUploadService.uploadUserAvatar(file);
        return ResponseEntity.ok(Map.of("url", url));
    }

    @DeleteMapping
    public ResponseEntity<Map<String, Boolean>> deleteImage(@RequestParam String url) {
        boolean deleted = fileUploadService.deleteImage(url);
        return ResponseEntity.ok(Map.of("deleted", deleted));
    }
}
