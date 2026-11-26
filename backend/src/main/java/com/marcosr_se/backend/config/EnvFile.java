package com.marcosr_se.backend.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnvFile {

    private final Map<String, String> values = new HashMap<>();

    public EnvFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("=", 2);
            if (parts.length == 2) {
                values.put(parts[0].trim(), parts[1].trim());
            }
        }
    }

    public String get(String name) {
        String value = values.get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Falta " + name + " en el fichero .env");
        }
        return value;
    }

    public static EnvFile load() throws IOException {
        Path here = Path.of(".env");
        if (Files.exists(here)) {
            return new EnvFile(here);
        }
        Path parent = Path.of("..", ".env");
        if (Files.exists(parent)) {
            return new EnvFile(parent);
        }
        throw new IllegalStateException("No encuentro el fichero .env (copia .env.example como .env)");
    }
}
