package com.ads.bd2.telemetria.dao.cassandra;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.ads.bd2.telemetria.modelo.RegistroTelemetria;
import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.Row;

public class DAOCassandraRegistroTelemetria {
    private static final String TABLE = CassandraUtils.KEYSPACE_NAME + ".registros_telemetria";

    private final CqlSession session;
    private final PreparedStatement findByPeriodoStatement;
    private final PreparedStatement insertStatement;
    private final PreparedStatement findParticoesStatement;
    private final PreparedStatement deleteByDispositivoStatement;

    public DAOCassandraRegistroTelemetria() {
        session = CassandraUtils.getSession();
        session.execute("CREATE TABLE IF NOT EXISTS " + TABLE
                + " (dispositivo_id text, dia_utc date, data_hora timestamp,"
                + " evento_id uuid, temperatura double, umidade double,"
                + " iluminacao double, ruido_decibeis double,"
                + " PRIMARY KEY ((dispositivo_id, dia_utc), data_hora, evento_id))");

        findByPeriodoStatement = session.prepare(
                "SELECT * FROM " + TABLE
                        + " WHERE dispositivo_id = ? AND dia_utc = ?"
                        + " AND data_hora >= ? AND data_hora <= ?");

        insertStatement = session.prepare(
                "INSERT INTO " + TABLE
                        + " (dispositivo_id, dia_utc, data_hora, evento_id,"
                        + " temperatura, umidade, iluminacao, ruido_decibeis)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?) IF NOT EXISTS");

        findParticoesStatement = session.prepare(
                "SELECT DISTINCT dispositivo_id, dia_utc FROM " + TABLE);

        deleteByDispositivoStatement = session.prepare(
                "DELETE FROM " + TABLE
                        + " WHERE dispositivo_id = ? AND dia_utc = ?");
    }

    public RegistroTelemetria insertOne(RegistroTelemetria registro) {
        Objects.requireNonNull(registro);
        Objects.requireNonNull(registro.getDispositivoId());
        Objects.requireNonNull(registro.getDataHora());

        if (registro.getEventoId() == null) {
            registro.setEventoId(UUID.randomUUID());
        }

        Instant dataHora = CassandraUtils.toInstant(registro.getDataHora());
        LocalDate diaUTC = dataHora.atOffset(ZoneOffset.UTC).toLocalDate();

        boolean inserted = session.execute(insertStatement.bind(
                registro.getDispositivoId(),
                diaUTC,
                dataHora,
                registro.getEventoId(),
                registro.getTemperatura(),
                registro.getUmidade(),
                registro.getIluminacao(),
                registro.getRuidoDecibeis())).wasApplied();

        return inserted ? registro : null;
    }

    public List<RegistroTelemetria> findByPeriodo(String dispositivoId, Date inicio, Date fim) {
        Objects.requireNonNull(dispositivoId);
        Objects.requireNonNull(inicio);
        Objects.requireNonNull(fim);

        Instant inicioInstant = CassandraUtils.toInstant(inicio);
        Instant fimInstant = CassandraUtils.toInstant(fim);

        LocalDate diaInicial = inicioInstant.atOffset(ZoneOffset.UTC).toLocalDate();
        LocalDate diaFinal = fimInstant.atOffset(ZoneOffset.UTC).toLocalDate();

        List<RegistroTelemetria> result = new ArrayList<>();

        for (LocalDate dia = diaInicial; !dia.isAfter(diaFinal); dia = dia.plusDays(1)) {
            for (Row row : session.execute(findByPeriodoStatement.bind(
                    dispositivoId, dia, inicioInstant, fimInstant))) {
                result.add(toRegistroTelemetria(row));
            }
        }

        return result;
    }

    private static RegistroTelemetria toRegistroTelemetria(Row row) {
        RegistroTelemetria registro = new RegistroTelemetria();
        registro.setEventoId(row.getUuid("evento_id"));
        registro.setDispositivoId(row.getString("dispositivo_id"));
        registro.setDataHora(Date.from(row.getInstant("data_hora")));
        registro.setTemperatura(row.getDouble("temperatura"));
        registro.setUmidade(row.getDouble("umidade"));
        registro.setIluminacao(row.getDouble("iluminacao"));
        registro.setRuidoDecibeis(row.getDouble("ruido_decibeis"));
        return registro;
    }

    public void deleteMany(String dispositivoId) {
        Objects.requireNonNull(dispositivoId);

        List<LocalDate> dias = new ArrayList<>();

        for (Row row : session.execute(findParticoesStatement.bind())) {
            if (dispositivoId.equals(row.getString("dispositivo_id"))) {
                dias.add(row.getLocalDate("dia_utc"));
            }
        }

        for (LocalDate dia : dias) {
            session.execute(deleteByDispositivoStatement.bind(dispositivoId, dia));
        }
    }
}
