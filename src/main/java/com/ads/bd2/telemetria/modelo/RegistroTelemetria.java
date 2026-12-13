package com.ads.bd2.telemetria.modelo;

import java.util.Date;
import java.util.UUID;

public class RegistroTelemetria {

    private UUID eventoId;
    private String dispositivoId;
    private Date dataHora;
    private double temperatura;
    private double umidade;
    private double iluminacao;
    private double ruidoDecibeis;

    public UUID getEventoId() {
        return eventoId;
    }

    public void setEventoId(UUID eventoId) {
        this.eventoId = eventoId;
    }

    public String getDispositivoId() {
        return dispositivoId;
    }

    public void setDispositivoId(String dispositivoId) {
        this.dispositivoId = dispositivoId;
    }

    public Date getDataHora() {
        return dataHora;
    }

    public void setDataHora(Date dataHora) {
        this.dataHora = dataHora;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public double getUmidade() {
        return umidade;
    }

    public void setUmidade(double umidade) {
        this.umidade = umidade;
    }

    public double getIluminacao() {
        return iluminacao;
    }

    public void setIluminacao(double iluminacao) {
        this.iluminacao = iluminacao;
    }

    public double getRuidoDecibeis() {
        return ruidoDecibeis;
    }

    public void setRuidoDecibeis(double ruidoDecibeis) {
        this.ruidoDecibeis = ruidoDecibeis;
    }
}
