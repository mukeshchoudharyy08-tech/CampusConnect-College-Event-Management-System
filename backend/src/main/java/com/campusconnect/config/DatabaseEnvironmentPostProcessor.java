package com.campusconnect.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Normalizes Railway/Render/Supabase PostgreSQL connection environment variables
 * (SPRING_DATASOURCE_URL, DATABASE_URL, or PGHOST/PGUSER/PGPASSWORD) and provides
 * a safe SQLite fallback if prod profile is active without PostgreSQL variables.
 */
public class DatabaseEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment env, SpringApplication application) {
        if (Arrays.asList(env.getActiveProfiles()).contains("test")) {
            return;
        }

        String springUrl = env.getProperty("SPRING_DATASOURCE_URL");
        String databaseUrl = env.getProperty("DATABASE_URL");
        String pgHost = env.getProperty("PGHOST");

        Map<String, Object> overrides = new HashMap<>();

        if (StringUtils.hasText(springUrl) && !springUrl.startsWith("${")) {
            normalizeUrlIntoOverrides(springUrl.trim(), env, overrides);
            applyPostgresOverrides(overrides);
        } else if (StringUtils.hasText(databaseUrl)) {
            normalizeUrlIntoOverrides(databaseUrl.trim(), env, overrides);
            applyPostgresOverrides(overrides);
            ensureProdProfile(env);
        } else if (StringUtils.hasText(pgHost)) {
            String port = env.getProperty("PGPORT", "5432");
            String db = env.getProperty("PGDATABASE", "railway");
            String jdbc = String.format("jdbc:postgresql://%s:%s/%s", pgHost.trim(), port.trim(), db.trim());
            overrides.put("spring.datasource.url", jdbc);
            copyIfPresent(env, "PGUSER", "spring.datasource.username", overrides);
            copyIfPresent(env, "PGPASSWORD", "spring.datasource.password", overrides);
            applyPostgresOverrides(overrides);
            ensureProdProfile(env);
        } else if (Arrays.asList(env.getActiveProfiles()).contains("prod")) {
            // Fall back cleanly to embedded SQLite when prod profile is active without DB env vars
            env.setActiveProfiles("sqlite");
            overrides.put("spring.datasource.url", "jdbc:sqlite:./data/campusconnect.db?journal_mode=WAL&busy_timeout=5000&foreign_keys=ON");
            overrides.put("spring.datasource.driver-class-name", "org.sqlite.JDBC");
            overrides.put("spring.datasource.username", "");
            overrides.put("spring.datasource.password", "");
            overrides.put("spring.datasource.hikari.maximum-pool-size", 1);
            overrides.put("spring.datasource.hikari.connection-init-sql", "PRAGMA foreign_keys=ON;");
            overrides.put("spring.jpa.database", "DEFAULT");
            overrides.put("spring.jpa.database-platform", "org.hibernate.community.dialect.SQLiteDialect");
        }

        if (!overrides.isEmpty()) {
            env.getPropertySources().addFirst(new MapPropertySource("campusConnectDbOverrides", overrides));
        }
    }

    private void applyPostgresOverrides(Map<String, Object> overrides) {
        overrides.put("spring.datasource.driver-class-name", "org.postgresql.Driver");
        overrides.put("spring.datasource.hikari.maximum-pool-size", 5);
        overrides.put("spring.datasource.hikari.connection-timeout", 15000);
        overrides.put("spring.datasource.hikari.data-source-properties.connectTimeout", 10);
        overrides.put("spring.datasource.hikari.data-source-properties.sslmode", "prefer");
        overrides.put("spring.datasource.hikari.data-source-properties.prepareThreshold", 0);
        overrides.put("spring.jpa.database", "POSTGRESQL");
        overrides.put("spring.jpa.database-platform", "org.hibernate.dialect.PostgreSQLDialect");
    }

    private void ensureProdProfile(ConfigurableEnvironment env) {
        if (!Arrays.asList(env.getActiveProfiles()).contains("prod")) {
            env.addActiveProfile("prod");
        }
    }

    private void copyIfPresent(ConfigurableEnvironment env, String sourceKey, String targetKey, Map<String, Object> overrides) {
        String val = env.getProperty(sourceKey);
        if (StringUtils.hasText(val) && !StringUtils.hasText(env.getProperty("SPRING_DATASOURCE_USERNAME"))
                && targetKey.equals("spring.datasource.username")) {
            overrides.put(targetKey, val.trim());
        } else if (StringUtils.hasText(val) && !StringUtils.hasText(env.getProperty("SPRING_DATASOURCE_PASSWORD"))
                && targetKey.equals("spring.datasource.password")) {
            overrides.put(targetKey, val);
        }
    }

    private void normalizeUrlIntoOverrides(String rawUrl, ConfigurableEnvironment env, Map<String, Object> overrides) {
        if (rawUrl.startsWith("jdbc:")) {
            overrides.put("spring.datasource.url", rawUrl);
            return;
        }
        if (rawUrl.startsWith("postgres://") || rawUrl.startsWith("postgresql://")) {
            try {
                String normalizedScheme = rawUrl.startsWith("postgres://")
                        ? "postgresql://" + rawUrl.substring("postgres://".length())
                        : rawUrl;
                URI uri = URI.create(normalizedScheme);
                int port = uri.getPort() > 0 ? uri.getPort() : 5432;
                String path = StringUtils.hasText(uri.getPath()) ? uri.getPath() : "/postgres";
                String query = StringUtils.hasText(uri.getRawQuery()) ? "?" + uri.getRawQuery() : "";
                String jdbcUrl = String.format("jdbc:postgresql://%s:%d%s%s", uri.getHost(), port, path, query);
                overrides.put("spring.datasource.url", jdbcUrl);

                if (StringUtils.hasText(uri.getRawUserInfo())) {
                    String[] creds = uri.getRawUserInfo().split(":", 2);
                    if (!StringUtils.hasText(env.getProperty("SPRING_DATASOURCE_USERNAME"))) {
                        overrides.put("spring.datasource.username", URLDecoder.decode(creds[0], StandardCharsets.UTF_8));
                    }
                    if (creds.length > 1 && !StringUtils.hasText(env.getProperty("SPRING_DATASOURCE_PASSWORD"))) {
                        overrides.put("spring.datasource.password", URLDecoder.decode(creds[1], StandardCharsets.UTF_8));
                    }
                }
            } catch (IllegalArgumentException ignored) {
                overrides.put("spring.datasource.url", rawUrl);
            }
        }
    }
}
