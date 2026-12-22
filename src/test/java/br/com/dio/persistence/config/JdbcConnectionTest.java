package br.com.dio.persistence.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;

import org.junit.jupiter.api.Test;

class JdbcConnectionTest {

    @Test
    void shouldConnectToBoardDatabase() throws Exception {

        try (Connection connection = ConnectionConfig.getConnection()) {

            assertTrue(connection.isValid(5));

            assertEquals("board", connection.getCatalog());

        }
    }
}