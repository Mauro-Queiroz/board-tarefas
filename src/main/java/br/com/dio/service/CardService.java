package br.com.dio.service;

import br.com.dio.exception.CardBlockedException;
import br.com.dio.exception.CardFinishedException;
import br.com.dio.exception.EntityNotFoundException;
import br.com.dio.persistence.dao.BlockDAO;
import br.com.dio.persistence.dao.BoardColumnDAO;
import br.com.dio.persistence.dao.CardDAO;
import br.com.dio.persistence.entity.BoardColumnKindEnum;
import br.com.dio.persistence.entity.CardEntity;

import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;

@AllArgsConstructor
public class CardService {

    private final Connection connection;

    // Criar cartão somente na coluna inicial.
    public CardEntity insert(final CardEntity entity)
            throws SQLException {

        var columnDAO = new BoardColumnDAO(connection);

        var column = columnDAO.findById(
                entity.getBoardColumn().getId()
        ).orElseThrow(() ->
                new EntityNotFoundException("Coluna não encontrada.")
        );

        if (column.getKind() != BoardColumnKindEnum.INITIAL) {
            throw new IllegalArgumentException(
                    "O cartão deve ser criado na coluna inicial."
            );
        }

        entity.setBoardColumn(column);

        try {
            var cardDAO = new CardDAO(connection);

            cardDAO.insert(entity);

            connection.commit();

            return entity;

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }

    // Mover cartão para a próxima coluna.
    public void moveToNextColumn(final Long cardId)
            throws SQLException {

        var cardDAO = new CardDAO(connection);
        var columnDAO = new BoardColumnDAO(connection);
        var blockDAO = new BlockDAO(connection);

        var card = cardDAO.findById(cardId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Cartão não encontrado: " + cardId
                        )
                );

        var currentColumn = columnDAO.findById(
                card.getBoardColumn().getId()
        ).orElseThrow(() ->
                new EntityNotFoundException("Coluna não encontrada.")
        );

        // Verifica se o cartão já está em uma coluna final.
        if (currentColumn.getKind() == BoardColumnKindEnum.FINAL
                || currentColumn.getKind() == BoardColumnKindEnum.CANCEL) {

            throw new CardFinishedException(
                    "O cartão já está em uma coluna final."
            );
        }

        // Verifica se o cartão está bloqueado.
        var block = blockDAO.findByCardId(cardId);

        if (block.isPresent()
                && block.get().getUnblockedAt() == null) {

            throw new CardBlockedException(
                    "Não é possível mover um cartão bloqueado."
            );
        }

        // Recupera as colunas do quadro.
        var columns = columnDAO.findByBoardId(
                currentColumn.getBoard().getId()
        );

        // Localiza a posição da coluna atual.
        int currentIndex = -1;

        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i).getId().equals(currentColumn.getId())) {
                currentIndex = i;
                break;
            }
        }
   
        if (currentIndex == -1
                || currentIndex + 1 >= columns.size()) {

            throw new CardFinishedException(
                    "Não existe uma próxima coluna."
            );
        }

        // Atualiza a coluna do cartão.
        var nextColumn = columns.get(currentIndex + 1);

        try {
            cardDAO.updateColumn(cardId, nextColumn.getId());

            connection.commit();

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }
}
