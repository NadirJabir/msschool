package et.edu.mechara.sms.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RenderDataSourceConfigTest {
    @Test
    void parsesRenderUriAndDecodesCredentials() {
        var parsed = RenderDataSourceConfig.parse("postgres://school:pa%3Ass@db.example:5432/school?sslmode=require");
        assertEquals("jdbc:postgresql://db.example:5432/school?sslmode=require", parsed.jdbcUrl());
        assertEquals("school", parsed.username());
        assertEquals("pa:ss", parsed.password());
    }

    @Test
    void acceptsJdbcPostgresUrls() {
        var parsed = RenderDataSourceConfig.parse("jdbc:postgresql://school:secret@db.example:5432/school");
        assertEquals("jdbc:postgresql://db.example:5432/school", parsed.jdbcUrl());
        assertEquals("school", parsed.username());
        assertEquals("secret", parsed.password());
    }
}
