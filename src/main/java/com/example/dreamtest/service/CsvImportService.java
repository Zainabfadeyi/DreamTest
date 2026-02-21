package com.example.dreamtest.service;

import com.example.dreamtest.model.Analytics;
import com.example.dreamtest.model.ProcessedFile;
import com.example.dreamtest.model.enums.*;
import com.example.dreamtest.repository.AnalyticsRepository;
import com.example.dreamtest.repository.ProcessedFileRepository;
import com.opencsv.CSVReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileReader;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CsvImportService {

    private final AnalyticsRepository analyticsRepository;
    private  final ProcessedFileRepository processedFileRepository;

//    public void importAllFromDirectory(String directoryPath) {
//        try (Stream<Path> paths = Files.walk(Paths.get(directoryPath))) {
//            paths
//                    .filter(Files::isRegularFile)
//                    .filter(path -> path.toString().endsWith(".csv"))
//                    .forEach(path -> {
//                        System.out.println("--- Processing file: " + path.getFileName() + " ---");
//                        importCsv(path.toString());
//                    });
//        } catch (Exception e) {
//            System.err.println("Could not read directory: " + e.getMessage());
//        }
//    }
public void importAllFromDirectory(String directoryPath) {
    try (Stream<Path> paths = Files.walk(Paths.get(directoryPath))) {
        paths
                .filter(Files::isRegularFile)
                .filter(path -> path.toString().endsWith(".csv"))
                .forEach(path -> {
                    String fileName = path.getFileName().toString();

                    // CHECK: Has this file been imported before?
                    if (processedFileRepository.existsById(fileName)) {
                        System.out.println("Skipping already processed file: " + fileName);
                        return;
                    }

                    System.out.println("--- Processing new file: " + fileName + " ---");
                    importCsv(path.toString());

                    // MARK AS PROCESSED: Save to DB so we don't do it again
                    processedFileRepository.save(new ProcessedFile(fileName));
                });
    } catch (Exception e) {
        System.err.println("Could not read directory: " + e.getMessage());
    }
}

public void importCsv(String filePath) {
    try (CSVReader reader = new CSVReaderBuilder(new FileReader(filePath))
            .withSkipLines(1)
            .build()) {

        List<Analytics> entities = new ArrayList<>();
        String[] line;
        int count = 0;

        while ((line = reader.readNext()) != null) {
            try {
                if (line.length < 5 || getOrNull(line[2]) == null) continue;

                Analytics analytics = Analytics.builder()
                        .merchantId(getOrNull(line[1]))
                        .eventTimestamp(parseDateSafe(line[2]))
                        .product(parseEnum(Product.class, line[3]))
                        .eventType(parseEnum(EventType.class, line[4]))
                        .amount(parseBigDecimal(line[5]))
                        .status(parseEnum(EventStatus.class, line[6]))
                        .channel(parseEnum(Channel.class, line[7]))
                        .region(getOrNull(line[8]))
                        .merchantTier(parseEnum(MerchantTier.class, line[9]))
                        .build();

                entities.add(analytics);

                // SAVE EVERY 500 ROWS to keep memory low
                if (entities.size() >= 500) {
                    analyticsRepository.saveAll(entities);
                    entities.clear();
                }
            } catch (Exception e) {
                System.out.println("Skipping row in " + filePath + " due to error: " + e.getMessage());
            }
        }

        // Save the remaining ones
        if (!entities.isEmpty()) {
            analyticsRepository.saveAll(entities);
        }

        System.out.println("Finished file: " + filePath);

    } catch (Exception e) {
        System.err.println("Failed to process file " + filePath + ": " + e.getMessage());
    }
}
    // Helper methods to handle nulls and parsing
    private String getOrNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }

    private <E extends Enum<E>> E parseEnum(Class<E> enumClass, String value) {
        String cleanValue = getOrNull(value);
        return cleanValue != null ? Enum.valueOf(enumClass, cleanValue.toUpperCase()) : null;
    }



    private LocalDateTime parseDate(String value, DateTimeFormatter formatter) {
        String cleanValue = getOrNull(value);
        // Add logic here if your CSV date format includes 'T' or different patterns
        return cleanValue != null ? LocalDateTime.parse(cleanValue.replace(" ", "T")) : null;
    }

    private UUID parseUuid(String value) {
        String cleanValue = getOrNull(value);
        return cleanValue != null ? UUID.fromString(cleanValue) : null;
    }

    private LocalDateTime parseDateSafe(String value) {
        String clean = getOrNull(value);
        // If the value is "NOT-A-DATE" or empty, return current time or null
        if (clean == null || clean.equalsIgnoreCase("NOT-A-DATE")) {
            return LocalDateTime.now();
        }

        // Handle "2024-01-01" vs "2024-01-01 10:00:00"
        if (clean.length() == 10) {
            return LocalDate.parse(clean).atStartOfDay();
        }
        return LocalDateTime.parse(clean.replace(" ", "T"));
    }

    private BigDecimal parseBigDecimal(String value) {
        String clean = getOrNull(value);
        if (clean == null) return BigDecimal.ZERO;
        // Removes non-numeric characters except decimals and minus signs
        String numeric = clean.replaceAll("[^0-9.\\-]", "");
        return numeric.isEmpty() ? BigDecimal.ZERO : new BigDecimal(numeric);
    }
}