package br.com.dio.persistence.entity;

import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class BlockEntity {

    private Long id;
    private OffsetDateTime blockedAt;
    private String blockReason;
    private OffsetDateTime unblockedAt;
    private String unblockReason;
    private Long cardId;
}
//src/test/java/br/com/dio/persistence/dao/CardDAOTest.java