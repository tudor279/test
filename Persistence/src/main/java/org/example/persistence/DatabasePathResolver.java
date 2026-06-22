package org.example.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class DatabasePathResolver {

    private DatabasePathResolver() {
    }

    public static String resolveJdbcUrl() {
        Path dataDir = resolveDataDirectory();
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new IllegalStateException("Nu pot crea directorul data: " + dataDir, e);
        }
        Path dbFile = dataDir.resolve("MutariMPP.db");
        String path = dbFile.toAbsolutePath().toString().replace('\\', '/');
        return "jdbc:sqlite:" + path;
    }

    public static Path resolveDataDirectory() {
        return Paths.get(System.getProperty("user.dir"), "data");
    }
}
