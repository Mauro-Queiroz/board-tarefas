package br.com.dio;

import br.com.dio.persistence.migration.MigrationStrategy;
import static br.com.dio.persistence.config.ConnectionConfig.getConnection;

public class Main {

    public static void main(String[] args) throws Exception {

        // Executa as migrações do banco de dados.
        try (var connection = getConnection()) {
            new MigrationStrategy(connection).executeMigration();
        }

        // Abre o menu interativo.
        try (var connection = getConnection()) {
            new MainMenu(connection).execute();   
        }
    }
}

