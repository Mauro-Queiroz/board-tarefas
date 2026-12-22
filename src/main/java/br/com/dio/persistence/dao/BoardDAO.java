package br.com.dio.persistence.dao;

import br.com.dio.persistence.entity.BoardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@AllArgsConstructor
public class BoardDAO {

    private final Connection connection;

    public BoardEntity insert(final BoardEntity entity) throws SQLException {

        var sql = "INSERT INTO BOARDS (name) VALUES (?)";

        try (var statement = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, entity.getName());

            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException(
                            "Não foi possível obter o ID do quadro inserido."
                    );
                }
            }
        }

        return entity;
    }

    public Optional<BoardEntity> findById(final Long id) throws SQLException {

        var sql = "SELECT id, name FROM BOARDS WHERE id = ?";

        try (var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (var resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    var entity = new BoardEntity();

                    entity.setId(resultSet.getLong("id"));
                    entity.setName(resultSet.getString("name"));

                    return Optional.of(entity);
                }
            }
        }

        return Optional.empty();
    }

    public boolean exists(final Long id) throws SQLException {

        var sql = "SELECT 1 FROM BOARDS WHERE id = ?";

        try (var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (var resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public void delete(final Long id) throws SQLException {

        var sql = "DELETE FROM BOARDS WHERE id = ?";

        try (var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            statement.executeUpdate();
        }
    }
}