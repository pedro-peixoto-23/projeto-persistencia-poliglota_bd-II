package com.ads.bd2.telemetria.dao.riak;

import com.ads.bd2.telemetria.modelo.EstadoDispositivo;
import com.basho.riak.client.api.commands.kv.UpdateValue;

public class UpdateValueRiakEstadoDispositivo extends UpdateValue.Update<EstadoDispositivo> {

    private EstadoDispositivo update;

    public UpdateValueRiakEstadoDispositivo(EstadoDispositivo update) {
        this.update = update;
    }

    @Override
    public EstadoDispositivo apply(EstadoDispositivo t) {

        if (t == null) {
            t = new EstadoDispositivo();
        }

        t.setDispositivoId(update.getDispositivoId());
        t.setOnline(update.isOnline());
        t.setStatusTemperatura(update.getStatusTemperatura());
        t.setStatusUmidade(update.getStatusUmidade());
        t.setStatusIluminacao(update.getStatusIluminacao());
        t.setStatusRuido(update.getStatusRuido());

        return t;
    }
}
