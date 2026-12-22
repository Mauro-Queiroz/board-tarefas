package br.com.dio.persistence.dao;

import br.com.dio.persistence.entity.BoardColumnEntity;
import br.com.dio.persistence.entity.BoardColumnKindEnum;
import br.com.dio.persistence.entity.CardEntity;
import br.com.dio.persistence.entity.BoardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class BoardColumnDAO {

    private final Connection connection;

    public BoardColumnEntity insert(final BoardColumnEntity entity)
            throws SQLException {

        var sql = """
                INSERT INTO BOARDS_COLUMNS
                (name, `order`, kind, board_id)
                VALUES (?, ?, ?, ?)
                """;

        try (var statement = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, entity.getName());
            statement.setInt(2, entity.getOrder());
            statement.setString(3, entity.getKind().name());
            statement.setLong(4, entity.getBoard().getId());

            statement.executeUpdate();

            try (var generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException(
                            "Não foi possível obter o ID da coluna inserida."
                    );
                }
            }
        }

        return entity;
    }

    public Optional<BoardColumnEntity> findById(final Long id)
            throws SQLException {

        var sql = """
                SELECT
                    bc.id,
                    bc.name,
                    bc.`order`,
                    bc.kind,
                    bc.board_id
                FROM BOARDS_COLUMNS bc
                WHERE bc.id = ?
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

    public List<BoardColumnEntity> findByBoardId(final Long boardId)
            throws SQLException {

        var sql = """
                SELECT
                    bc.id AS column_id,
                    bc.name AS column_name,
                    bc.`order` AS column_order,
                    bc.kind AS column_kind,
                    bc.board_id,
                    c.id AS card_id,
                    c.title AS card_title,
                    c.description AS card_description
                FROM BOARDS_COLUMNS bc
                LEFT JOIN CARDS c
                    ON c.board_column_id = bc.id
                WHERE bc.board_id = ?
                ORDER BY bc.`order`, c.id
                """;

        List<BoardColumnEntity> columns = new ArrayList<>();

        try (var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, boardId);

            try (var resultSet = statement.executeQuery()) {

                BoardColumnEntity currentColumn = null;

                while (resultSet.next()) {

                    Long columnId = resultSet.getLong("column_id");

                    if (currentColumn == null
                            || !currentColumn.getId().equals(columnId)) {

                        currentColumn = new BoardColumnEntity();

                        currentColumn.setId(columnId);
                        currentColumn.setName(
                                resultSet.getString("column_name"));
                        currentColumn.setOrder(
                                resultSet.getInt("column_order"));
                        currentColumn.setKind(
                                BoardColumnKindEnum.findByName(
                                        resultSet.getString("column_kind")));

                        columns.add(currentColumn);
                    }

                    Long cardId = resultSet.getObject(
                            "card_id", Long.class);

                    if (cardId != null) {

                        CardEntity card = new CardEntity();

                        card.setId(cardId);
                        card.setTitle(
                                resultSet.getString("card_title"));
                        card.setDescription(
                                resultSet.getString("card_description"));

                        card.setBoardColumn(currentColumn);

                        currentColumn.getCards().add(card);
                    }
                }
            }
        }

        return columns;
    }

    public void delete(final Long id) throws SQLException {

        var sql = "DELETE FROM BOARDS_COLUMNS WHERE id = ?";

        try (var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            statement.executeUpdate();
        }
    }
    /*private BoardColumnEntity mapRow(final ResultSet resultSet)
            throws SQLException {
        var entity = new BoardColumnEntity();
        entity.setId(resultSet.getLong("id"));
        entity.setName(resultSet.getString("name"));
        entity.setOrder(resultSet.getInt("order"));
        entity.setKind(
                BoardColumnKindEnum.findByName(
                        resultSet.getString("kind")));
        return entity;
    }*/
    private BoardColumnEntity mapRow(final ResultSet resultSet)
            throws SQLException {

        var entity = new BoardColumnEntity();

        entity.setId(resultSet.getLong("id"));
        entity.setName(resultSet.getString("name"));
        entity.setOrder(resultSet.getInt("order"));

        entity.setKind(
                BoardColumnKindEnum.findByName(
                        resultSet.getString("kind")));

        var board = new BoardEntity();
        board.setId(resultSet.getLong("board_id"));

        entity.setBoard(board);

        return entity;
    }
}