package com.example.dreamtest.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner run(CsvImportService service) {
        return args -> {
            // This gets the root folder of the project automatically
            String projectRoot = System.getProperty("user.dir");

            // Constructs the path to the 'data' folder inside your project
            String folderPath = projectRoot + File.separator + "data";

            System.out.println("Checking for CSV files in: " + folderPath);
            service.importAllFromDirectory(folderPath);
        };
    }
}
