package util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Настройки приложения из db/application.yml.
 * Любое значение можно переопределить снаружи, не пересобирая war:
 * system property (-Dapp.uploadDir=...) или переменная окружения (APP_UPLOAD_DIR=...).
 */
public final class AppConfig {

    private static final String CONFIG_PATH = "db/application.yml";

    private static final Map<String, String> VALUES = load();

    private AppConfig() {
    }

    public static String get(String key) {
        String fromProperty = System.getProperty("app." + key);
        if (fromProperty != null && !fromProperty.isBlank()) {
            return fromProperty;
        }
        String fromEnv = System.getenv("APP_" + toEnvName(key));
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }
        String fromYaml = VALUES.get(key);
        if (fromYaml == null || fromYaml.isBlank()) {
            throw new IllegalStateException("Не задана настройка '" + key + "' (" + CONFIG_PATH + ")");
        }
        return fromYaml;
    }

    public static Path getPath(String key) {
        return Path.of(get(key)).toAbsolutePath().normalize();
    }

    private static String toEnvName(String key) {
        return key.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase();
    }

    private static Map<String, String> load() {
        Map<String, String> yaml = new HashMap<>();
        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream(CONFIG_PATH)) {
            if (input == null) {
                throw new IllegalStateException("Не найден " + CONFIG_PATH + " в classpath");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    int colonIndex = trimmed.indexOf(':');
                    if (trimmed.isEmpty() || trimmed.startsWith("#") || colonIndex == -1) {
                        continue;
                    }
                    String key = trimmed.substring(0, colonIndex).trim();
                    String value = trimmed.substring(colonIndex + 1).trim();
                    if (!value.isEmpty()) {
                        yaml.put(key, value);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить " + CONFIG_PATH, e);
        }
        return yaml;
    }
}
