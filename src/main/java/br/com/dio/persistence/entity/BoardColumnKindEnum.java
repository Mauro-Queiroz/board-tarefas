package br.com.dio.persistence.entity;

import java.util.stream.Stream;

public enum BoardColumnKindEnum {

    INITIAL,
    FINAL,
    CANCEL,
    PENDING;

    public static BoardColumnKindEnum findByName(final String name) {
        return Stream.of(BoardColumnKindEnum.values())   
                .filter(column -> column.name().equals(name))
                .findFirst()
                .orElseThrow();
    }

}