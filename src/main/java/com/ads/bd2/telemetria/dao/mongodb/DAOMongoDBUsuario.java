package com.ads.bd2.telemetria.dao.mongodb;

import java.util.Objects;

import org.bson.types.ObjectId;

import com.ads.bd2.telemetria.modelo.Usuario;
import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.IndexOptions;

public class DAOMongoDBUsuario {
    private final MongoCollection<Usuario> usuarios;

    public DAOMongoDBUsuario() {
        MongoDatabase database = MongoUtils.getClient().getDatabase(MongoUtils.DATABASE_NAME);
        usuarios = database.getCollection("usuarios", Usuario.class);
        usuarios.createIndex(Indexes.ascending("email"), new IndexOptions().unique(true));
    }

    public Usuario findOne(ObjectId id) {
        return usuarios.find(Filters.eq("_id", Objects.requireNonNull(id))).first();
    }

    public Usuario findByEmail(String email) {
        return usuarios.find(Filters.eq("email", Objects.requireNonNull(email))).first();
    }

    public Usuario insertOne(Usuario usuario) {
        Objects.requireNonNull(usuario);
        try {
            usuarios.insertOne(usuario);
            return usuario;
        } catch (MongoException e) {
            return null;
        }
    }

    public Usuario deleteOne(ObjectId id) {
        Objects.requireNonNull(id);
        try {
            return usuarios.findOneAndDelete(Filters.eq("_id", id));
        } catch (MongoException e) {
            return null;
        }
    }
}