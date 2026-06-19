package com.rebootchan.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class DatabaseUrlAdapter {

    private DatabaseUrlAdapter() {
    }

    public static void applyFromEnvironment(Map<String, String> environment) {
        String databaseUrl = environment.get("DATABASE_URL");
        if (!hasText(databaseUrl)) {
            return;
        }

        ConvertedDatabaseUrl converted = convert(databaseUrl);
        setIfMissing("spring.datasource.url", "SPRING_DATASOURCE_URL", converted.jdbcUrl(), environment);
        if (hasText(converted.username())) {
            setIfMissing("spring.datasource.username", "SPRING_DATASOURCE_USERNAME", converted.username(), environment);
        }
        if (hasText(converted.password())) {
            setIfMissing("spring.datasource.password", "SPRING_DATASOURCE_PASSWORD", converted.password(), environment);
        }
    }

    public static ConvertedDatabaseUrl convert(String databaseUrl) {
        if (databaseUrl.startsWith("jdbc:")) {
            return new ConvertedDatabaseUrl(databaseUrl, null, null);
        }

        URI uri = URI.create(databaseUrl);
        String scheme = uri.getScheme();
        if (!"postgres".equalsIgnoreCase(scheme) && !"postgresql".equalsIgnoreCase(scheme)) {
            throw new IllegalArgumentException("Only PostgreSQL DATABASE_URL values are supported.");
        }
        if (!hasText(uri.getHost()) || !hasText(uri.getPath())) {
            throw new IllegalArgumentException("DATABASE_URL must include host and database path.");
        }

        StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://")
            .append(uri.getHost());
        if (uri.getPort() != -1) {
            jdbcUrl.append(':').append(uri.getPort());
        }
        jdbcUrl.append(uri.getRawPath());
        if (hasText(uri.getRawQuery())) {
            jdbcUrl.append('?').append(uri.getRawQuery());
        }

        String username = null;
        String password = null;
        if (hasText(uri.getRawUserInfo())) {
            String[] parts = uri.getRawUserInfo().split(":", 2);
            username = decode(parts[0]);
            if (parts.length > 1) {
                password = decode(parts[1]);
            }
        }

        return new ConvertedDatabaseUrl(jdbcUrl.toString(), username, password);
    }

    private static void setIfMissing(String systemProperty, String environmentKey, String value, Map<String, String> environment) {
        if (!hasText(System.getProperty(systemProperty)) && !hasText(environment.get(environmentKey))) {
            System.setProperty(systemProperty, value);
        }
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public record ConvertedDatabaseUrl(String jdbcUrl, String username, String password) {
    }
}
