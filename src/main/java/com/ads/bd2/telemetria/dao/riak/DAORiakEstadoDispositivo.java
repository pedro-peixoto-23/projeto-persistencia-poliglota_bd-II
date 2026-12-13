package com.ads.bd2.telemetria.dao.riak;

import com.ads.bd2.telemetria.modelo.EstadoDispositivo;
import com.basho.riak.client.api.RiakClient;
import com.basho.riak.client.api.commands.kv.DeleteValue;
import com.basho.riak.client.api.commands.kv.FetchValue;
import com.basho.riak.client.api.commands.kv.UpdateValue;
import com.basho.riak.client.core.query.Location;
import com.basho.riak.client.core.query.Namespace;

public class DAORiakEstadoDispositivo {

    private static final String BUCKET_NAME = "estado_dispositivo";
    private static final String BUCKET_TYPE = "default";
    private static final Namespace BUCKET_NAMESPACE = new Namespace(BUCKET_TYPE, BUCKET_NAME);

    private Location getLocation(String key) {
        return new Location(BUCKET_NAMESPACE, key);
    }

    public EstadoDispositivo fetch(String key) {
        RiakClient client = RiakUtils.getClient();

        FetchValue fetchOp = new FetchValue.Builder(getLocation(key))
                .build();

        try {
            EstadoDispositivo fetchedObject = client
                    .execute(fetchOp)
                    .getValue(EstadoDispositivo.class);

            return fetchedObject;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar no bucket " + BUCKET_NAME + " com a key: " + key, e);
        }
    }

    public void update(String key, EstadoDispositivo value) {
        RiakClient client = RiakUtils.getClient();

        UpdateValueRiakEstadoDispositivo updateValue = new UpdateValueRiakEstadoDispositivo(value);

        UpdateValue updateOp = new UpdateValue.Builder(getLocation(key))
                .withUpdate(updateValue)
                .build();

        try {
            client.execute(updateOp);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar estado no bucket: " + BUCKET_NAME, e);
        }
    }

    public void delete(String key) {
        RiakClient client = RiakUtils.getClient();

        DeleteValue deleteOp = new DeleteValue.Builder(getLocation(key))
                .build();

        try {
            client.execute(deleteOp);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao deletar no bucket " + BUCKET_NAME + " com a key: " + key, e);
        }
    }
}