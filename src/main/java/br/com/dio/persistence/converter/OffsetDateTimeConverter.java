package br.com.dio.persistence.converter;

import java.sql.Timestamp;
import java.time.OffsetDateTime;

public class OffsetDateTimeConverter {

    public static Timestamp toTimestamp(final OffsetDateTime dateTime) {
        return dateTime == null ? null : Timestamp.from(dateTime.toInstant());
    }

    public static OffsetDateTime toOffsetDateTime(final Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant().atOffset(java.time.ZoneOffset.UTC);
    }

}
