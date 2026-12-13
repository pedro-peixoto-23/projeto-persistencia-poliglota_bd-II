package com.ads.bd2.telemetria.dao.cassandra;

import java.net.InetSocketAddress;
import java.time.Instant;
import java.util.Date;

import com.datastax.oss.driver.api.core.CqlSession;

public final class CassandraUtils {

    private static final String HOST = "localhost";
    private static final int PORT = 9042;
    private static final String LOCAL_DATACENTER = "datacenter1";
    public static final String KEYSPACE_NAME = "telemetria";
    private static volatile CqlSession session;

    private CassandraUtils() {
    }

    public static CqlSession getSession() {
        if (session == null) {
            synchronized (CassandraUtils.class) {
                if (session == null) {
                    session = createSession();
                }
            }
        }
        return session;
    }

    static Instant toInstant(Date date) {
        return date == null ? null : date.toInstant();
    }

    private static CqlSession createSession() {
        CqlSession session = CqlSession.builder()
                .addContactPoint(new InetSocketAddress(HOST, PORT))
                .withLocalDatacenter(LOCAL_DATACENTER)
                .build();

        session.execute("CREATE KEYSPACE IF NOT EXISTS " + CassandraUtils.KEYSPACE_NAME
                + " WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1}");

        return session;
    }
}
