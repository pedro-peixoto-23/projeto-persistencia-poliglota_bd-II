package com.ads.bd2.telemetria.modelo;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.types.ObjectId;

public class Usuario {

    @BsonId
    private ObjectId id;
    private String email;
    private String senhaHash;

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }
}
