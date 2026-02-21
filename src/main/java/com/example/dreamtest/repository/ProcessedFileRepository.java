package com.example.dreamtest.repository;

import com.example.dreamtest.model.ProcessedFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedFileRepository extends JpaRepository<ProcessedFile, String> {

}
