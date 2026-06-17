package com.module_25.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class FileData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    private String savedName;

    @Column(unique = true)
    private String otp;

    @Column(unique = true)
    private String token;

    private boolean otpUsed;

    private LocalDateTime expiryTime;
}
