package br.com.dio.service;

import br.com.dio.dto.BoardColumnDTO;
import br.com.dio.dto.BoardDetailsDTO;
import br.com.dio.persistence.dao.BoardColumnDAO;
import br.com.dio.persistence.dao.BoardDAO;
import br.com.dio.persistence.entity.BoardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

@AllArgsConstructor
public class BoardQueryService {

    private final Connection connection;

    public Optional<BoardEntity> findById(final Long id) throws SQLException {
        var dao = new BoardDAO(connection);
        var boardColumnDAO = new BoardColumnDAO(connection);
        var optional = dao.findById(id);

        if (optional.isPresent()) {
            var entity = optional.get();

            entity.setBoardColumns(
                    boardColumnDAO.findByBoardId(entity.getId())
            );

            return Optional.of(entity);
        }

        return Optional.empty();
    }

    public Optional<BoardDetailsDTO> showBoardDetails(final Long id) throws SQLException {
        var dao = new BoardDAO(connection);
        var boardColumnDAO = new BoardColumnDAO(connection);
        var optional = dao.findById(id);

        if (optional.isPresent()) {
            var entity = optional.get();

            var columns = boardColumnDAO.findByBoardId(entity.getId());

            var columnsDTO = columns.stream()
                    .map(column -> new BoardColumnDTO(
                            column.getId(),
                            column.getName(),
                            column.getKind(),
                            column.getCards().size()
                    ))
                    .toList();

            var dto = new BoardDetailsDTO(
                    entity.getId(),
                    entity.getName(),
                    columnsDTO
            );

            return Optional.of(dto);  
        }

        return Optional.empty();
    }
}
