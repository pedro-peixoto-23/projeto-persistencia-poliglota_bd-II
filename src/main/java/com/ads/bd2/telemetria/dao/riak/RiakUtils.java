package com.ads.bd2.telemetria.dao.riak;

import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

import com.basho.riak.client.api.RiakClient;
import com.basho.riak.client.core.RiakCluster;
import com.basho.riak.client.core.RiakNode;

public class RiakUtils {

    private static volatile RiakClient client;

    private RiakUtils() {
    }

    private static RiakCluster getCluster() throws UnknownHostException {
        List<RiakNode> nodes = new ArrayList<>();

        RiakNode node1 = new RiakNode.Builder()
                .withRemoteAddress("127.0.0.1")
                .withRemotePort(8087)
                .build();

        nodes.add(node1);

        RiakCluster cluster = new RiakCluster.Builder(nodes)
                .build();

        cluster.start();

        return cluster;
    }

    public static RiakClient getClient() {
        try {
            if (client == null) {
                synchronized (RiakUtils.class) {
                    if (client == null) {
                        client = new RiakClient(getCluster());
                    }
                }
            }
            return client;
        } catch (UnknownHostException e) {
            throw new RuntimeException("Erro ao criar o RiakClient", e);
        }
    }
}