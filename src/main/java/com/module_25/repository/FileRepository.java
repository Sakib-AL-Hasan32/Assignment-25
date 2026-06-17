package com.module_25.repository;

import com.module_25.entity.FileData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FileRepository extends JpaRepository<FileData,Long> {
    Optional<FileData> findByOtp (String otp);
    Optional<FileData> findByToken (String token);
    List<FileData> findAllByExpiryTimeBefore(LocalDateTime time);
}
