package et.edu.mechara.sms.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Configuration
@Profile("render")
public class RenderDataSourceConfig {
    @Bean
    HikariDataSource dataSource(@Value("${DATABASE_URL:}") String databaseUrl,
                                @Value("${DB_POOL_MAXIMUM_SIZE:10}") int maximumPoolSize,
                                @Value("${DB_POOL_MINIMUM_IDLE:2}") int minimumIdle,
                                @Value("${DB_POOL_CONNECTION_TIMEOUT:30000}") long connectionTimeout,
                                @Value("${DB_POOL_IDLE_TIMEOUT:600000}") long idleTimeout,
                                @Value("${DB_POOL_MAX_LIFETIME:1800000}") long maxLifetime) {
        if (databaseUrl.isBlank()) {
            throw new IllegalStateException("DATABASE_URL must be set when the render profile is active");
        }
        DatabaseConnection connection = parse(databaseUrl);
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(connection.jdbcUrl());
        dataSource.setUsername(connection.username());
        dataSource.setPassword(connection.password());
        dataSource.setMaximumPoolSize(maximumPoolSize);
        dataSource.setMinimumIdle(minimumIdle);
        dataSource.setConnectionTimeout(connectionTimeout);
        dataSource.setIdleTimeout(idleTimeout);
        dataSource.setMaxLifetime(maxLifetime);
        return dataSource;
    }

    static DatabaseConnection parse(String input) {
        if (input.startsWith("jdbc:postgresql://")) {
            try {
                URI uri = URI.create(input.substring("jdbc:".length()));
                String[] credentials = credentials(uri.getRawUserInfo(), uri.getRawQuery());
                return new DatabaseConnection(jdbcUrl(uri), credentials[0], credentials[1]);
            } catch (RuntimeException exception) {
                throw new IllegalArgumentException("Invalid PostgreSQL DATABASE_URL", exception);
            }
        }
        if (!input.startsWith("postgres://") && !input.startsWith("postgresql://")) {
            throw new IllegalArgumentException("DATABASE_URL must use postgres, postgresql, or jdbc:postgresql");
        }
        try {
            URI uri = URI.create(input);
            String[] credentials = credentials(uri.getRawUserInfo(), uri.getRawQuery());
            return new DatabaseConnection(jdbcUrl(uri), credentials[0], credentials[1]);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Invalid PostgreSQL DATABASE_URL", exception);
        }
    }

    private static String jdbcUrl(URI uri) {
        String authority = uri.getRawAuthority();
        int at = authority.lastIndexOf('@');
        if (at >= 0) authority = authority.substring(at + 1);
        return "jdbc:postgresql://" + authority + (uri.getRawPath() == null ? "" : uri.getRawPath())
                + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
    }

    private static String[] credentials(String rawInfo, String rawQuery) {
        if (rawInfo != null && rawInfo.contains(":")) {
            int separator = rawInfo.indexOf(':');
            return new String[]{decode(rawInfo.substring(0, separator)), decode(rawInfo.substring(separator + 1))};
        }
        String username = null;
        String password = null;
        if (rawQuery != null) {
            for (String parameter : rawQuery.split("&")) {
                String[] pair = parameter.split("=", 2);
                if (pair.length != 2) continue;
                if (pair[0].equals("user") || pair[0].equals("username")) username = decode(pair[1]);
                if (pair[0].equals("password")) password = decode(pair[1]);
            }
        }
        if (username == null || password == null) {
            throw new IllegalArgumentException("DATABASE_URL must include username and password");
        }
        return new String[]{username, password};
    }

    private static String decode(String value) {
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }

    record DatabaseConnection(String jdbcUrl, String username, String password) {}
}
