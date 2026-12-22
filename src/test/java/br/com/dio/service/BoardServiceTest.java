package br.com.dio.service;

import br.com.dio.persistence.config.ConnectionConfig;
import br.com.dio.persistence.dao.BoardColumnDAO;
import br.com.dio.persistence.dao.BoardDAO;
import br.com.dio.persistence.entity.BoardColumnEntity;
import br.com.dio.persistence.entity.BoardColumnKindEnum;
import br.com.dio.persistence.entity.BoardEntity;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardServiceTest {

    @Test
    void shouldInsertBoardWithFourColumns() throws Exception {

        try (Connection connection = ConnectionConfig.getConnection()) {

            var board = new BoardEntity();

            board.setName("Board Teste " + UUID.randomUUID());

            board.setBoardColumns(List.of(
                    createColumn("A Fazer", 0,
                            BoardColumnKindEnum.INITIAL),

                    createColumn("Em Andamento", 1,
                            BoardColumnKindEnum.PENDING),

                    createColumn("Concluído", 2,
                            BoardColumnKindEnum.FINAL),

                    createColumn("Cancelado", 3,
                            BoardColumnKindEnum.CANCEL)
            ));

            try {
                // Insere o quadro e suas quatro colunas.
                var service = new BoardService(connection);
                service.insert(board);

                // Verifica se o quadro recebeu um ID.
                assertNotNull(board.getId());

                // Consulta o quadro no banco.
                var boardDAO = new BoardDAO(connection);
                var savedBoard = boardDAO.findById(board.getId());

                assertTrue(savedBoard.isPresent());

                assertEquals(board.getName(),
                        savedBoard.get().getName());

                // Consulta as colunas do quadro.
                var columnDAO = new BoardColumnDAO(connection);
                var columns = columnDAO.findByBoardId(board.getId());

                assertEquals(4, columns.size());  

                assertEquals("A Fazer", columns.get(0).getName());
                assertEquals("Em Andamento", columns.get(1).getName());
                assertEquals("Concluído", columns.get(2).getName());
                assertEquals("Cancelado", columns.get(3).getName());

                // Verifica se todas as colunas receberam IDs.
                columns.forEach(column ->
                        assertNotNull(column.getId()));

            } finally {

                // Remove o quadro de teste e suas colunas.
                if (board.getId() != null) {
                    new BoardService(connection).delete(board.getId());
                }
            }
        }
    }

    private BoardColumnEntity createColumn(
            final String name,
            final int order,
            final BoardColumnKindEnum kind) {

        var column = new BoardColumnEntity();

        column.setName(name);
        column.setOrder(order);
        column.setKind(kind);

        return column;
    }
}