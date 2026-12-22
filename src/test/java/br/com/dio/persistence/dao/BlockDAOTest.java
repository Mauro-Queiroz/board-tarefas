package br.com.dio.persistence.dao;

import br.com.dio.persistence.config.ConnectionConfig;
import br.com.dio.persistence.entity.BlockEntity;
import br.com.dio.persistence.entity.BoardColumnEntity;
import br.com.dio.persistence.entity.BoardColumnKindEnum;
import br.com.dio.persistence.entity.BoardEntity;
import br.com.dio.persistence.entity.CardEntity;
import br.com.dio.service.BoardService;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockDAOTest {

    @Test
    void shouldInsertFindAndUnblockCard() throws Exception {

        try (Connection connection = ConnectionConfig.getConnection()) {

            var board = new BoardEntity();
            board.setName("Board Block Teste " + UUID.randomUUID());

            var column = new BoardColumnEntity();
            column.setName("A Fazer");
            column.setOrder(0);
            column.setKind(BoardColumnKindEnum.INITIAL);

            board.setBoardColumns(List.of(column));

            try {
                // Cria o quadro e a coluna.
                new BoardService(connection).insert(board);

                assertNotNull(column.getId());

                // Cria um cartão.
                var card = new CardEntity();
                card.setTitle("Cartão para bloqueio");
                card.setDescription("Teste de bloqueio");

                var cardColumn = new BoardColumnEntity();
                cardColumn.setId(column.getId());

                card.setBoardColumn(cardColumn);

                var cardDAO = new CardDAO(connection);
                cardDAO.insert(card);

                assertNotNull(card.getId());

                // Cria o bloqueio.
                var block = new BlockEntity();
                block.setBlockedAt(
                        OffsetDateTime.now(ZoneOffset.UTC));
                block.setBlockReason("Motivo do bloqueio");
                block.setCardId(card.getId());

                var blockDAO = new BlockDAO(connection);   

                blockDAO.insert(block);

                assertNotNull(block.getId());

                // Consulta o bloqueio.
                var savedBlock = blockDAO.findByCardId(card.getId());

                assertTrue(savedBlock.isPresent());

                assertEquals("Motivo do bloqueio",
                        savedBlock.get().getBlockReason());

                assertEquals(card.getId(),
                        savedBlock.get().getCardId());

                assertNotNull(savedBlock.get().getBlockedAt());

                // Desbloqueia o cartão.
                blockDAO.unblock(
                        block.getId(),
                        "Cartão desbloqueado no teste");

                var unblocked = blockDAO.findByCardId(card.getId());

                assertTrue(unblocked.isPresent());

                assertNotNull(unblocked.get().getUnblockedAt());

                assertEquals("Cartão desbloqueado no teste",
                        unblocked.get().getUnblockReason());

            } finally {

                // Desfaz todas as operações do teste.
                connection.rollback();

                // Exclui o quadro de teste.
                if (board.getId() != null) {
                    new BoardService(connection).delete(board.getId());
                }
            }
        }
    }
}