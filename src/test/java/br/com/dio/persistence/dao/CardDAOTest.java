package br.com.dio.persistence.dao;

import br.com.dio.persistence.config.ConnectionConfig;
import br.com.dio.persistence.entity.BoardColumnEntity;
import br.com.dio.persistence.entity.BoardColumnKindEnum;
import br.com.dio.persistence.entity.BoardEntity;
import br.com.dio.persistence.entity.CardEntity;
import br.com.dio.service.BoardService;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardDAOTest {

    @Test
    void shouldInsertFindAndDeleteCard() throws Exception {

        try (Connection connection = ConnectionConfig.getConnection()) {

            var board = new BoardEntity();
            board.setName("Board Card Teste " + UUID.randomUUID());

            var column = new BoardColumnEntity();
            column.setName("A Fazer");
            column.setOrder(0);
            column.setKind(BoardColumnKindEnum.INITIAL);

            board.setBoardColumns(List.of(column));

            try {
                // Cria o quadro e sua coluna.
                new BoardService(connection).insert(board);

                assertNotNull(board.getId());
                assertNotNull(column.getId());

                // Cria o cartão.
                var card = new CardEntity();
                card.setTitle("Cartão de teste");
                card.setDescription("Testando o CardDAO");

                var cardColumn = new BoardColumnEntity();
                cardColumn.setId(column.getId());

                card.setBoardColumn(cardColumn);

                var dao = new CardDAO(connection);

                // Testa a inserção.
                dao.insert(card);

                assertNotNull(card.getId());

                // Testa a consulta pelo ID.
                var savedCard = dao.findById(card.getId());

                assertTrue(savedCard.isPresent());

                assertEquals("Cartão de teste",
                        savedCard.get().getTitle());

                assertEquals("Testando o CardDAO",
                        savedCard.get().getDescription());

                assertEquals(column.getId(),
                        savedCard.get().getBoardColumn().getId());

                // Testa a consulta dos cartões da coluna.
                var cards = dao.findByBoardColumnId(column.getId());

                assertEquals(1, cards.size());
                assertEquals(card.getId(), cards.get(0).getId());

                // Testa a exclusão.
                dao.delete(card.getId());

                var deletedCard = dao.findById(card.getId());

                assertTrue(deletedCard.isEmpty());

            } finally {

                // Desfaz as operações dos cartões.
                connection.rollback();

                // Exclui o quadro de teste.
                if (board.getId() != null) {
                    new BoardService(connection).delete(board.getId());
                }
            }
        }
    }
}

