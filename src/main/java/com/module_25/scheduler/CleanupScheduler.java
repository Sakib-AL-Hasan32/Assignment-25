package com.module_25.scheduler;

import com.module_25.entity.FileData;
import com.module_25.repository.FileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CleanupScheduler {

    private final FileRepository repository;

    @Scheduled(fixedRate = 60000)
    public void cleanUp() {

        List<FileData> expired = repository.findAllByExpiryTimeBefore(LocalDateTime.now());

        if (expired.isEmpty())
            return;

        log.info("Cleanup: found {} expired file(s) to remove.", expired.size());

        for (FileData file : expired) {
            try {
                boolean deleted = Files.deleteIfExists(Paths.get("uploads/" + file.getSavedName()));
                if (deleted) {
                    log.info("Deleted file from disk: {}", file.getSavedName());
                } else {
                    log.warn("File not found on disk (already removed?): {}", file.getSavedName());
                }
            } catch (IOException e) {
                log.error("Failed to delete file {}: {}", file.getSavedName(), e.getMessage());
            }
        }

        repository.deleteAll(expired);
        log.info("Cleanup: removed {} expired record(s) from the database.", expired.size());
    }
}