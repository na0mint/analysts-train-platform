package com.analysts.platform.config;

public record AppConfig(
        String dbUrl,
        String dbUsername,
        String dbPassword,
        String jwtSecret,
        int port
) {
    /**
     * Создаёт конфигурацию из переменных окружения, используя значения по умолчанию при их отсутствии.
     *
     * @return экземпляр {@link AppConfig} с параметрами из окружения или значениями по умолчанию
     */
    public static AppConfig load() {
        return new AppConfig(
                env("DB_URL", "jdbc:postgresql://localhost:5432/traindb"),
                env("DB_USERNAME", "postgres"),
                env("DB_PASSWORD", "postgres"),
                env("JWT_SECRET", "analysts-train-platform-secret-key-minimum-256-bits-long!!"),
                Integer.parseInt(env("PORT", "8080"))
        );
    }

    private static String env(String key, String def) {
        String v = System.getenv(key);
        return v != null && !v.isBlank() ? v : def;
    }
}
