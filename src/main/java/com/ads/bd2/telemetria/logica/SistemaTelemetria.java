package com.ads.bd2.telemetria.logica;

import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.bson.types.ObjectId;

import com.ads.bd2.telemetria.dao.mongodb.DAOMongoDBUsuario;
import com.ads.bd2.telemetria.dao.mongodb.DAOMongoDBDispositivo;
import com.ads.bd2.telemetria.dao.cassandra.DAOCassandraRegistroTelemetria;
import com.ads.bd2.telemetria.dao.riak.DAORiakEstadoDispositivo;

import com.ads.bd2.telemetria.modelo.Usuario;
import com.ads.bd2.telemetria.modelo.Dispositivo;
import com.ads.bd2.telemetria.modelo.Localizacao;
import com.ads.bd2.telemetria.modelo.RegistroTelemetria;
import com.ads.bd2.telemetria.modelo.EstadoDispositivo;

public class SistemaTelemetria {

    private final DAOMongoDBUsuario usuarioDAO = new DAOMongoDBUsuario();
    private final DAOMongoDBDispositivo dispositivoDAO = new DAOMongoDBDispositivo();
    private final DAOCassandraRegistroTelemetria telemetriaDAO = new DAOCassandraRegistroTelemetria();
    private final DAORiakEstadoDispositivo estadoDAO = new DAORiakEstadoDispositivo();

    public Usuario cadastrarUsuario(String email, String senha) {
        email = email.trim().toLowerCase(Locale.ROOT);

        if (email.isEmpty() || senha.isBlank()) {
            return null;
        }

        if (usuarioDAO.findByEmail(email) != null) {
            return null;
        }

        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setSenhaHash(SenhaUtils.gerarHash(senha));

        return usuarioDAO.insertOne(usuario);
    }

    public Usuario login(String email, String senha) {
        email = email.trim().toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioDAO.findByEmail(email);

        if (usuario != null && SenhaUtils.verificarSenha(senha, usuario.getSenhaHash())) {
            return usuario;
        }

        return null;
    }

    public boolean removerConta(ObjectId usuarioId) {
        if (usuarioDAO.findOne(usuarioId) == null) {
            return false;
        }

        List<Dispositivo> dispositivos = dispositivoDAO.findByUsuarioId(usuarioId);

        for (Dispositivo dispositivo : dispositivos) {
            if (!removerDispositivo(usuarioId, dispositivo.getId())) {
                return false;
            }
        }

        return usuarioDAO.deleteOne(usuarioId) != null;
    }

    public Dispositivo cadastrarDispositivo(ObjectId usuarioId, String nome, String descricao, Localizacao localizacao) {
        if (usuarioDAO.findOne(usuarioId) == null) {
            return null;
        }

        Dispositivo dispositivo = new Dispositivo();
        dispositivo.setUsuarioId(usuarioId);
        dispositivo.setNome(nome);
        dispositivo.setDescricao(descricao);
        dispositivo.setLocalizacao(localizacao);

        return dispositivoDAO.insertOne(dispositivo);
    }

    public List<Dispositivo> listarDispositivos(ObjectId usuarioId) {
        return dispositivoDAO.findByUsuarioId(usuarioId);
    }

    public boolean removerDispositivo(ObjectId usuarioId, ObjectId dispositivoId) {
        if (!pertenceAoUsuario(usuarioId, dispositivoId)) {
            return false;
        }

        telemetriaDAO.deleteMany(dispositivoId.toHexString());
        estadoDAO.delete(dispositivoId.toHexString());

        return dispositivoDAO.deleteOne(dispositivoId) != null;
    }

    public RegistroTelemetria registrarMudancaTelemetria(ObjectId usuarioId, ObjectId dispositivoId, double temperatura, double umidade, double iluminacao, double ruidoDecibeis) {
        if (!pertenceAoUsuario(usuarioId, dispositivoId)) {
            return null;
        }

        RegistroTelemetria registro = new RegistroTelemetria();
        registro.setDispositivoId(dispositivoId.toHexString());
        registro.setDataHora(new Date());
        registro.setTemperatura(temperatura);
        registro.setUmidade(umidade);
        registro.setIluminacao(iluminacao);
        registro.setRuidoDecibeis(ruidoDecibeis);

        return telemetriaDAO.insertOne(registro);
    }

    public List<RegistroTelemetria> consultarHistorico(ObjectId usuarioId,
                                                       ObjectId dispositivoId,
                                                       Date inicio, Date fim) {
        if (!pertenceAoUsuario(usuarioId, dispositivoId) || inicio.after(fim)) {
            return null;
        }

        return telemetriaDAO.findByPeriodo(dispositivoId.toHexString(), inicio, fim);
    }

    public boolean atualizarEstado(ObjectId usuarioId, ObjectId dispositivoId,
                                   boolean online, String statusTemperatura,
                                   String statusUmidade, String statusIluminacao,
                                   String statusRuido) {
        if (!pertenceAoUsuario(usuarioId, dispositivoId)) {
            return false;
        }

        if (!statusValido(statusTemperatura) || !statusValido(statusUmidade)
                || !statusValido(statusIluminacao) || !statusValido(statusRuido)) {
            return false;
        }

        EstadoDispositivo estado = new EstadoDispositivo();
        estado.setDispositivoId(dispositivoId.toHexString());
        estado.setOnline(online);
        estado.setStatusTemperatura(statusTemperatura);
        estado.setStatusUmidade(statusUmidade);
        estado.setStatusIluminacao(statusIluminacao);
        estado.setStatusRuido(statusRuido);

        estadoDAO.update(estado.getDispositivoId(), estado);

        return true;
    }

    public EstadoDispositivo consultarEstado(ObjectId usuarioId, ObjectId dispositivoId) {
        if (!pertenceAoUsuario(usuarioId, dispositivoId)) {
            return null;
        }

        return estadoDAO.fetch(dispositivoId.toHexString());
    }

    private boolean pertenceAoUsuario(ObjectId usuarioId, ObjectId dispositivoId) {
        Dispositivo dispositivo = dispositivoDAO.findOne(dispositivoId);

        return dispositivo != null && usuarioId.equals(dispositivo.getUsuarioId());
    }

    private boolean statusValido(String status) {
        return "OK".equals(status) || "ERRO".equals(status);
    }


}
