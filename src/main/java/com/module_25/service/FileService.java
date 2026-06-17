package com.module_25.service;

import com.module_25.entity.FileData;
import com.module_25.repository.FileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository repository;
    private final String UPLOAD_DIR = "uploads/";

    private final SecureRandom secureRandom = new SecureRandom();

    public FileData upload(MultipartFile file) throws Exception {

        if (file == null || file.isEmpty())
            throw new RuntimeException("No file provided or file is empty.");

        String savedName = UUID.randomUUID().toString();
        Files.createDirectories(Paths.get(UPLOAD_DIR));

        Files.copy(file.getInputStream(),
                Paths.get(UPLOAD_DIR + savedName),
                StandardCopyOption.REPLACE_EXISTING);

        String otp = String.format("%06d", secureRandom.nextInt(1000000));

        FileData data = new FileData();

        data.setFileName(file.getOriginalFilename());
        data.setSavedName(savedName);
        data.setOtp(otp);
        data.setToken(UUID.randomUUID().toString());
        data.setOtpUsed(false);
        data.setExpiryTime(LocalDateTime.now().plusMinutes(10));

        return repository.save(data);
    }

    public String verifyOtp(String otp) {

        FileData data = repository.findByOtp(otp).orElseThrow(() -> new NoSuchElementException("OTP not found."));

        if(data.isOtpUsed())
            throw new RuntimeException("OTP already used");
        if(data.getExpiryTime().isBefore(LocalDateTime.now()))
            throw new RuntimeException("OTP expired");

        data.setOtpUsed(true);
        repository.save(data);
        return data.getToken();
    }

    public Resource download(String token) throws Exception {

        FileData data = repository.findByToken(token)
                .orElseThrow(() -> new NoSuchElementException("Download token not found."));

        if(data.getExpiryTime().isBefore(LocalDateTime.now()))
            throw new RuntimeException("File expired");
        Path path = Paths.get(UPLOAD_DIR + data.getSavedName());

        if (!Files.exists(path)) {
            throw new RuntimeException("File not found on disk. It may have already been deleted.");
        }

        return new UrlResource(path.toUri());
    }

    public FileData getFileByToken(String token) {
        return repository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));
    }
}