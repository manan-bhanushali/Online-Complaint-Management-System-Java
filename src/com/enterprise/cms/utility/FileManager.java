package com.enterprise.cms.utility;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * File I/O manager that handles CSV serialization and deserialization,
 * conforming to standard CSV escaping guidelines (RFC-4180).
 */
public class FileManager {

    /**
     * Parses a single CSV line into a list of string tokens, ignoring commas inside double quotes.
     */
    public static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        if (line == null || line.trim().isEmpty()) {
            return result;
        }

        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                // Handle escaped double quotes inside quotes ("")
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    currentField.append('"');
                    i++; // skip next quote
                } else {
                    // Toggle quote mode
                    inQuotes = !inQuotes;
                }
            } else if (c == ',') {
                if (inQuotes) {
                    currentField.append(c);
                } else {
                    result.add(currentField.toString());
                    currentField.setLength(0); // Clear builder
                }
            } else {
                currentField.append(c);
            }
        }
        // Add final field
        result.add(currentField.toString());
        return result;
    }

    /**
     * Converts a list of fields into a standard CSV escaped string.
     */
    public static String toCsvLine(List<String> fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.size(); i++) {
            String field = fields.get(i);
            if (field == null) {
                field = "";
            }
            
            // Check if field needs to be quoted
            boolean needsQuotes = field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r");
            
            if (needsQuotes) {
                sb.append('"');
                // Escape existing quotes
                sb.append(field.replace("\"", "\"\""));
                sb.append('"');
            } else {
                sb.append(field);
            }

            if (i < fields.size() - 1) {
                sb.append(',');
            }
        }
        return sb.toString();
    }

    /**
     * Reads all records from a CSV file. Creates parent directories and empty file if not exists.
     */
    public static List<List<String>> loadData(String filePath) throws IOException {
        List<List<String>> data = new ArrayList<>();
        File file = new File(filePath);
        
        // Create files and folders if they don't exist
        if (!file.exists()) {
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            file.createNewFile();
            return data;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Skip empty lines
                if (line.trim().isEmpty()) continue;
                data.add(parseCsvLine(line));
            }
        }
        return data;
    }

    /**
     * Writes all records to a CSV file. Overwrites existing contents.
     */
    public static void saveData(String filePath, List<List<String>> records) throws IOException {
        File file = new File(filePath);
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }

        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file, false), StandardCharsets.UTF_8))) {
            for (List<String> record : records) {
                bw.write(toCsvLine(record));
                bw.newLine();
            }
        }
    }
}
