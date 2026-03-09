package com.quicklinks.launcher.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.quicklinks.launcher.model.LinkEntry;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles reading and writing the config.json file stored in ~/.quicklinks/config.json
 */
public class ConfigService {

    private static final String CONFIG_DIR = System.getProperty("user.home") + File.separator + ".quicklinks";
    private static final String CONFIG_FILE = CONFIG_DIR + File.separator + "config.json";

    private final ObjectMapper mapper;

    public ConfigService() {
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
        ensureConfigDirectoryExists();
    }

    private void ensureConfigDirectoryExists() {
        try {
            Path dir = Paths.get(CONFIG_DIR);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
            Path file = Paths.get(CONFIG_FILE);
            if (!Files.exists(file)) {
                mapper.writeValue(file.toFile(), new ArrayList<>());
            }
        } catch (IOException e) {
            System.err.println("[ConfigService] Failed to initialize config directory: " + e.getMessage());
        }
    }

    /**
     * Loads the list of link entries from config.json.
     * Returns an empty list if the file is missing or corrupt.
     */
    public List<LinkEntry> loadLinks() {
        try {
            File file = new File(CONFIG_FILE);
            if (!file.exists() || file.length() == 0) {
                return new ArrayList<>();
            }
            return mapper.readValue(file, new TypeReference<List<LinkEntry>>() {});
        } catch (IOException e) {
            System.err.println("[ConfigService] Failed to load config: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Persists the given list of link entries to config.json.
     */
    public void saveLinks(List<LinkEntry> links) {
        try {
            mapper.writeValue(new File(CONFIG_FILE), links);
            System.out.println("[ConfigService] Saved " + links.size() + " entries to " + CONFIG_FILE);
        } catch (IOException e) {
            System.err.println("[ConfigService] Failed to save config: " + e.getMessage());
        }
    }

    public String getConfigFilePath() {
        return CONFIG_FILE;
    }
}
