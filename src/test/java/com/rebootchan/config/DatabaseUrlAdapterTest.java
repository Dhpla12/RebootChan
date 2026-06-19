package com.rebootchan.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DatabaseUrlAdapterTest {

    @Test
    void convertsHostedPostgresUrlToJdbcUrl() {
        DatabaseUrlAdapter.ConvertedDatabaseUrl converted = DatabaseUrlAdapter.convert(
            "postgresql://site_user:p%40ssword@postgres.internal:5432/rebootchan?sslmode=require"
        );

        assertThat(converted.jdbcUrl()).isEqualTo("jdbc:postgresql://postgres.internal:5432/rebootchan?sslmode=require");
        assertThat(converted.username()).isEqualTo("site_user");
        assertThat(converted.password()).isEqualTo("p@ssword");
    }
}
