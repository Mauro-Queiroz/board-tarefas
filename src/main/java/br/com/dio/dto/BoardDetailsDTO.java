package br.com.dio.dto;

import java.util.List;

import br.com.dio.persistence.entity.BoardColumnEntity;

public record BoardDetailsDTO(Long id,
                              String name,
                              List<BoardColumnDTO> columns) {

}
