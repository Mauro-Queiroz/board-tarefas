package br.com.dio.service;

import br.com.dio.exception.EntityNotFoundException;
import br.com.dio.persistence.dao.BlockDAO;
import br.com.dio.persistence.dao.CardDAO;
import br.com.dio.persistence.entity.BlockEntity;

import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@AllArgsConstructor
public class BlockService {

    private final Connection connection;

    // Bloquear cartão.
    public BlockEntity block(final Long cardId, final String reason)
            throws SQLException {

        var cardDAO = new CardDAO(connection);

        cardDAO.findById(cardId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Cartão não encontrado: " + cardId
                        )
                );

        var blockDAO = new BlockDAO(connection);

        // Impede novo bloqueio se já estiver bloqueado.
        var currentBlock = blockDAO.findByCardId(cardId);

        if (currentBlock.isPresent()
                && currentBlock.get().getUnblockedAt() == null) {

            throw new IllegalStateException(
                    "Este cartão já está bloqueado."
            );
        }

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "O motivo do bloqueio é obrigatório."
            );
        }

        var block = new BlockEntity();

        block.setCardId(cardId);
        block.setBlockedAt(OffsetDateTime.now(ZoneOffset.UTC));
        block.setBlockReason(reason);

        try {
            blockDAO.insert(block);
            connection.commit();
            return block;

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    // Desbloquear cartão.
    public void unblock(final Long cardId, final String reason)
            throws SQLException {

        var cardDAO = new CardDAO(connection);

        cardDAO.findById(cardId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Cartão não encontrado: " + cardId
                        )
                );

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "O motivo do desbloqueio é obrigatório."
            );
        }

        var blockDAO = new BlockDAO(connection);

        var block = blockDAO.findByCardId(cardId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Não existe bloqueio para este cartão."
                        )
                );

        if (block.getUnblockedAt() != null) {
            throw new IllegalStateException(
                    "Este cartão já está desbloqueado."
            );
        }  

        try {
            blockDAO.unblock(block.getId(), reason);
            connection.commit();

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }
}