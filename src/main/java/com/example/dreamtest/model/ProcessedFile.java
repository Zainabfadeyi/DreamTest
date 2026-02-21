package com.example.dreamtest.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ProcessedFile {
    @Id
    private String filename;
    private LocalDateTime processedAt;

    public ProcessedFile(String filename) {
        this.filename = filename;
        this.processedAt = LocalDateTime.now();
    }
}