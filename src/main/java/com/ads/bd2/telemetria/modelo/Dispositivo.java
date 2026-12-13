package com.ads.bd2.telemetria.modelo;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.types.ObjectId;

public class Dispositivo {

    @BsonId
    private ObjectId id;
    private ObjectId usuarioId;
    private String nome;
    private String descricao;
    private Localizacao localizacao;

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public ObjectId getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(ObjectId usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Localizacao getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(Localizacao localizacao) {
        this.localizacao = localizacao;
    }
}
