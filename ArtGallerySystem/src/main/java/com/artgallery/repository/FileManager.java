package com.artgallery.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Shared helper used by the repositories to read and write
// the text files in the data/ folder (R4, R6).
public class FileManager {

    public static final String DATA_FOLDER = "data/";
    public static final String SEPARATOR = "|";

    // Reads all non-empty lines of a data file.
    // If the file does not exist, it is created and an empty list is returned.
    public static List<String> readLines(String fileName) {
        Path path = Paths.get(DATA_FOLDER + fileName);

        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path.getParent());
                Files.createFile(path);
                return new ArrayList<>();
            }

            return Files.readAllLines(path, StandardCharsets.UTF_8)
                    .stream()
                    .filter(line -> !line.trim().isEmpty())   // skip empty lines
                    .collect(Collectors.toList());

        } catch (IOException e) {
            System.out.println("Could not read " + fileName + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Overwrites a data file with the given lines (one record per line).
    public static void writeLines(String fileName, List<String> lines) {
        Path path = Paths.get(DATA_FOLDER + fileName);

        try {
            Files.createDirectories(path.getParent());
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not save " + fileName + ": " + e.getMessage());
        }
    }
}