package com.module_25.controller;

import com.module_25.entity.FileData;
import com.module_25.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class FileController {
    private final FileService service;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) throws Exception {

        FileData data = service.upload(file);

        return ResponseEntity.ok(Map.of(
                "otp", data.getOtp(),
                "expiresAt", data.getExpiryTime(),
                "message", "File uploaded successfully."
        ));
    }

    @GetMapping("/verify/{otp}")
    public ResponseEntity<Map<String, String>> verify(@PathVariable String otp) {

        if (otp == null || !otp.matches("\\d{6}")) {
            return ResponseEntity.badRequest().body(Map.of("error", "OTP must be a 6-digit number."));
        }

        String token = service.verifyOtp(otp);

        return ResponseEntity.ok(Map.of(
                "download-link ", "http://localhost:8080/download/" + token,
                "message", "OTP verified. Use the download link within the remaining time window."
        ));
    }

    @GetMapping("/download/{token}")
    public ResponseEntity<Resource> download(@PathVariable String token) throws Exception {

        FileData fileData = service.getFileByToken(token);

        Resource resource = service.download(token);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(fileData.getFileName())
                                .build()
                                .toString()
                )
                .contentType(
                        MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}