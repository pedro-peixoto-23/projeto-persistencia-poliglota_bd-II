package com.ads.bd2.telemetria.dao.mongodb;

import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;

import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

public final class MongoUtils {

    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    public static final String DATABASE_NAME = "telemetria";
    private static volatile MongoClient client;

    private MongoUtils() {
    }

    public static MongoClient getClient() {
        if (client == null) {
            synchronized (MongoUtils.class) {
                if (client == null) {
                    client = createClient();
                }
            }
        }
        return client;
    }

    private static MongoClient createClient() {
        CodecRegistry codecRegistry = CodecRegistries.fromRegistries(
                MongoClientSettings.getDefaultCodecRegistry(),
                CodecRegistries.fromProviders(PojoCodecProvider.builder().automatic(true).build()));

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new com.mongodb.ConnectionString(CONNECTION_STRING))
                .codecRegistry(codecRegistry)
                .build();

        return MongoClients.create(settings);
    }
}
