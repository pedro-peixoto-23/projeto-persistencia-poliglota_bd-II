package com.ads.bd2.telemetria.modelo;

public class EstadoDispositivo {

    private String dispositivoId;
    private boolean online;
    private String statusTemperatura;
    private String statusUmidade;
    private String statusIluminacao;
    private String statusRuido;

    public String getDispositivoId() {
        return dispositivoId;
    }

    public void setDispositivoId(String dispositivoId) {
        this.dispositivoId = dispositivoId;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public String getStatusTemperatura() {
        return statusTemperatura;
    }

    public void setStatusTemperatura(String statusTemperatura) {
        this.statusTemperatura = statusTemperatura;
    }

    public String getStatusUmidade() {
        return statusUmidade;
    }

    public void setStatusUmidade(String statusUmidade) {
        this.statusUmidade = statusUmidade;
    }

    public String getStatusIluminacao() {
        return statusIluminacao;
    }

    public void setStatusIluminacao(String statusIluminacao) {
        this.statusIluminacao = statusIluminacao;
    }

    public String getStatusRuido() {
        return statusRuido;
    }

    public void setStatusRuido(String statusRuido) {
        this.statusRuido = statusRuido;
    }
}
