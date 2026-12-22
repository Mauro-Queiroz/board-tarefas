package br.com.dio.persistence.dao;

import br.com.dio.persistence.entity.BlockEntity;
import br.com.dio.persistence.converter.OffsetDateTimeConverter;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;

@AllArgsConstructor
public class BlockDAO {

    private final Connection connection;

    public BlockEntity insert(final BlockEntity entity)
            throws SQLException {

        var sql = """
                INSERT INTO BLOCKS
                (blocked_at, block_reason, unblocked_at,
                 unblock_reason, card_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (var statement = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setTimestamp(
                    1,
                    OffsetDateTimeConverter.toTimestamp(
                            entity.getBlockedAt()));

            statement.setString(2, entity.getBlockReason());

            statement.setTimestamp(
                    3,
                    OffsetDateTimeConverter.toTimestamp(
                            entity.getUnblockedAt()));

            if (entity.getUnblockReason() == null) {
                statement.setNull(4, Types.VARCHAR);
            } else {
                statement.setString(4, entity.getUnblockReason());
            }

            statement.setLong(5, entity.getCardId());

            statement.executeUpdate();

            try (var generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException(
                            "Não foi possível obter o ID do bloqueio inserido."
                    );
                }
            }
        }

        return entity;
    }

    public Optional<BlockEntity> findByCardId(final Long cardId)
            throws SQLException {

        var sql = """
                SELECT
                    id,
                    blocked_at,
                    block_reason,
                    unblocked_at,
                    unblock_reason,
                    card_id
                FROM BLOCKS
                WHERE card_id = ?
                ORDER BY blocked_at DESC
                LIMIT 1
                """;

        try (var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, cardId);

            try (var resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public void unblock(final Long id, final String reason)
            throws SQLException {

        var sql = """
                UPDATE BLOCKS
                SET unblocked_at = CURRENT_TIMESTAMP,
                    unblock_reason = ?
                WHERE id = ?
                  AND unblocked_at IS NULL
                """;

        try (var statement = connection.prepareStatement(sql)) {

            statement.setString(1, reason);
            statement.setLong(2, id);

            statement.executeUpdate();
        }
    }

    private BlockEntity mapRow(final ResultSet resultSet)
            throws SQLException {

        var entity = new BlockEntity();

        entity.setId(resultSet.getLong("id"));

        entity.setBlockedAt(
                OffsetDateTimeConverter.toOffsetDateTime(
                        resultSet.getTimestamp("blocked_at")));

        entity.setBlockReason(
                resultSet.getString("block_reason"));

        entity.setUnblockedAt(
                OffsetDateTimeConverter.toOffsetDateTime(
                        resultSet.getTimestamp("unblocked_at")));

        entity.setUnblockReason(
                resultSet.getString("unblock_reason"));

        entity.setCardId(resultSet.getLong("card_id"));

        return entity;
    }
}