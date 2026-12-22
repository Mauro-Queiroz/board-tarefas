package br.com.dio.persistence.dao;

import br.com.dio.persistence.entity.BoardColumnEntity;
import br.com.dio.persistence.entity.CardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class CardDAO {

    private final Connection connection;

    public CardEntity insert(final CardEntity entity)
            throws SQLException {

        var sql = """
                INSERT INTO CARDS
                (title, description, board_column_id)
                VALUES (?, ?, ?)
                """;

        try (var statement = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, entity.getTitle());
            statement.setString(2, entity.getDescription());
            statement.setLong(3, entity.getBoardColumn().getId());

            statement.executeUpdate();

            try (var generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException(
                            "Não foi possível obter o ID do cartão inserido."
                    );
                }
            }
        }

        return entity;
    }

    public Optional<CardEntity> findById(final Long id)
            throws SQLException {

        var sql = """
                SELECT
                    id,
                    title,
                    description,
                    board_column_id
                FROM CARDS
                WHERE id = ?
                """;

        try (var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (var resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<CardEntity> findByBoardColumnId(
            final Long boardColumnId) throws SQLException {

        var sql = """
                SELECT
                    id,
                    title,
                    description,
                    board_column_id
                FROM CARDS
                WHERE board_column_id = ?
                ORDER BY id
                """;

        List<CardEntity> cards = new ArrayList<>();

        try (var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, boardColumnId);

            try (var resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    cards.add(mapRow(resultSet));
                }
            }
        }

        return cards;
    }

    public void updateColumn(final Long cardId, final Long columnId)
            throws SQLException {

        var sql = """
                UPDATE CARDS
                SET board_column_id = ?
                WHERE id = ?
                """;

        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, columnId);
            statement.setLong(2, cardId);

            int updatedRows = statement.executeUpdate();

            if (updatedRows == 0) {
                throw new SQLException("Cartão não encontrado: " + cardId);
            }
        }
    }
    
    public void delete(final Long id) throws SQLException {

        var sql = "DELETE FROM CARDS WHERE id = ?";

        try (var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            statement.executeUpdate();
        }
    }

    private CardEntity mapRow(final ResultSet resultSet)
            throws SQLException {

        var entity = new CardEntity();

        entity.setId(resultSet.getLong("id"));
        entity.setTitle(resultSet.getString("title"));
        entity.setDescription(resultSet.getString("description"));

        var boardColumn = new BoardColumnEntity();
        boardColumn.setId(resultSet.getLong("board_column_id"));

        entity.setBoardColumn(boardColumn);

        return entity;
    }
}
