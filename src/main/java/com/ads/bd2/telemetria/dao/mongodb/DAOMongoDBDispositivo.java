package com.ads.bd2.telemetria.dao.mongodb;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.bson.types.ObjectId;

import com.ads.bd2.telemetria.modelo.Dispositivo;
import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;

public class DAOMongoDBDispositivo {
    private final MongoCollection<Dispositivo> dispositivos;

    public DAOMongoDBDispositivo() {
        MongoDatabase database = MongoUtils.getClient().getDatabase(MongoUtils.DATABASE_NAME);
        dispositivos = database.getCollection("dispositivos", Dispositivo.class);
        dispositivos.createIndex(Indexes.ascending("usuarioId"));
    }

    public Dispositivo findOne(ObjectId id) {
        return dispositivos.find(Filters.eq("_id", Objects.requireNonNull(id))).first();
    }

    public List<Dispositivo> findByUsuarioId(ObjectId usuarioId) {
        return dispositivos.find(Filters.eq("usuarioId", Objects.requireNonNull(usuarioId)))
                .into(new ArrayList<>());
    }

    public Dispositivo insertOne(Dispositivo dispositivo) {
        Objects.requireNonNull(dispositivo);
        try {
            dispositivos.insertOne(dispositivo);
            return dispositivo;
        } catch (MongoException e) {
            return null;
        }
    }

    public Dispositivo deleteOne(ObjectId id) {
        Objects.requireNonNull(id);
        try {
            return dispositivos.findOneAndDelete(Filters.eq("_id", id));
        } catch (MongoException e) {
            return null;
        }
    }
}