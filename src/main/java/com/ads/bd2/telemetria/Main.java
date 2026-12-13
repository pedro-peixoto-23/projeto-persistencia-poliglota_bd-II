package com.ads.bd2.telemetria;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

import org.bson.types.ObjectId;

import com.ads.bd2.telemetria.dao.mongodb.MongoUtils;
import com.ads.bd2.telemetria.dao.cassandra.CassandraUtils;
import com.ads.bd2.telemetria.dao.riak.RiakUtils;

import com.ads.bd2.telemetria.logica.SistemaTelemetria;
import com.ads.bd2.telemetria.modelo.Usuario;
import com.ads.bd2.telemetria.modelo.Dispositivo;
import com.ads.bd2.telemetria.modelo.Localizacao;
import com.ads.bd2.telemetria.modelo.RegistroTelemetria;
import com.ads.bd2.telemetria.modelo.EstadoDispositivo;

import com.mongodb.client.MongoClient;
import com.datastax.oss.driver.api.core.CqlSession;
import com.basho.riak.client.api.RiakClient;

public class Main {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in);
             MongoClient mongoClient = MongoUtils.getClient();
             CqlSession cassandraSession = CassandraUtils.getSession()) {

            RiakClient riakClient = RiakUtils.getClient();

            try {
                SistemaTelemetria sistema = new SistemaTelemetria();
                executarMenu(scanner, sistema);
            } finally {
                riakClient.shutdown();
            }

        } catch (RuntimeException e) {
            Terminal.imprimirMensagemErro("Erro na aplicacao: " + e.getMessage());
        }
    }

    private static void executarMenu(Scanner scanner, SistemaTelemetria sistema) {
        Usuario usuario = null;

        while (true) {
            if (usuario == null) {
                Terminal.imprimirMenuConta();
            } else {
                Terminal.imprimirMenuInternoDispositivo(usuario);
            }

            String opcao = Terminal.lerTexto(scanner, "Escolha uma opcao: ");

            if (opcao.equals("0")) {
                Terminal.imprimirMensagem("Encerrando aplicacao...");
                return;
            }

            try {
                if (usuario == null) {
                    switch (opcao) {
                        case "1.1" -> cadastrarUsuario(scanner, sistema);
                        case "1.2" -> usuario = login(scanner, sistema);
                        default -> Terminal.imprimirMensagemErro("Opcao invalida!");
                    }
                } else {
                    switch (opcao) {
                        case "1.3" -> {
                            if (removerConta(scanner, sistema, usuario)) {
                                usuario = null;
                            }
                        }
                        case "2.1" -> cadastrarDispositivo(scanner, sistema, usuario);
                        case "2.2" -> listarDispositivos(sistema, usuario);
                        case "2.3" -> removerDispositivo(scanner, sistema, usuario);
                        case "3.1" -> registrarTelemetria(scanner, sistema, usuario);
                        case "3.2" -> consultarHistorico(scanner, sistema, usuario);
                        case "4.1" -> atualizarEstado(scanner, sistema, usuario);
                        case "4.2" -> consultarStatus(sistema, usuario);
                        case "5" -> {
                            usuario = null;
                            Terminal.imprimirMensagem("Logout realizado.");
                        }
                        default -> Terminal.imprimirMensagemErro("Opcao invalida!");
                    }
                }
            } catch (RuntimeException e) {
                Terminal.imprimirMensagemErro(e.getMessage());
            }
        }
    }

    private static void cadastrarUsuario(Scanner scanner, SistemaTelemetria sistema) {
        Terminal.imprimirTitulo("Criando conta");

        String email = Terminal.lerTexto(scanner, "E-mail: ");
        String senha = Terminal.lerTexto(scanner, "Senha: ");

        Usuario usuario = sistema.cadastrarUsuario(email, senha);

        if (usuario == null) Terminal.imprimirMensagemErro("Nao foi possivel cadastrar o usuario.");
        else Terminal.imprimirMensagem("Usuario cadastrado com sucesso.");
    }

    private static Usuario login(Scanner scanner, SistemaTelemetria sistema) {
        Terminal.imprimirTitulo("Fazendo login");

        String email = Terminal.lerTexto(scanner, "E-mail: ");
        String senha = Terminal.lerTexto(scanner, "Senha: ");

        Usuario usuario = sistema.login(email, senha);

        if (usuario == null) Terminal.imprimirMensagemErro("E-mail ou senha incorretos.");
        else Terminal.imprimirMensagem("Login realizado com sucesso.");

        return usuario;
    }

    private static boolean removerConta(Scanner scanner, SistemaTelemetria sistema, Usuario usuario) {
        Terminal.imprimirTitulo("Removendo conta");

        Terminal.imprimirMensagem("Todos os seus dispositivos e dados associados serao removidos.");

        if (!Terminal.lerConfirmacao(scanner, "Confirma a remocao da conta (S/N)? ")) {
            Terminal.imprimirMensagem("Remocao cancelada.");
            return false;
        }

        try {
            if (sistema.removerConta(usuario.getId())) {
                Terminal.imprimirMensagem("Conta removida com sucesso.");
                return true;
            }
        } catch (RuntimeException e) {
            Terminal.imprimirMensagemErro(e.getMessage());
        }

        Terminal.imprimirMensagemErro("Nao foi possivel concluir a remocao da conta.");
        Terminal.imprimirMensagem("Alguns dados podem ter sido removidos.");

        return false;
    }

    private static void cadastrarDispositivo(Scanner scanner, SistemaTelemetria sistema, Usuario usuario) {
        Terminal.imprimirTitulo("Cadastrando dispositivo");

        String nome = Terminal.lerTexto(scanner, "Nome: ");
        String descricao = Terminal.lerTexto(scanner, "Descricao: ");

        Localizacao localizacao = new Localizacao();
        localizacao.setLatitude(Terminal.lerDouble(scanner, "Latitude: "));
        localizacao.setLongitude(Terminal.lerDouble(scanner, "Longitude: "));

        Dispositivo dispositivo = sistema.cadastrarDispositivo(usuario.getId(), nome, descricao, localizacao);

        if (dispositivo == null) Terminal.imprimirMensagemErro("Nao foi possivel cadastrar o dispositivo.");
        else Terminal.imprimirMensagem("Dispositivo cadastrado com sucesso. ID: " + dispositivo.getId());
    }

    private static void listarDispositivos(SistemaTelemetria sistema, Usuario usuario) {
        Terminal.imprimirTitulo("Meus dispositivos");

        List<Dispositivo> dispositivos = sistema.listarDispositivos(usuario.getId());

        if (dispositivos.isEmpty()) {
            Terminal.imprimirMensagem("Nenhum dispositivo cadastrado.");
        } else {
            for (Dispositivo dispositivo : dispositivos) {
                Terminal.imprimirDispositivo(dispositivo);
            }
        }
    }

    private static void removerDispositivo(Scanner scanner, SistemaTelemetria sistema, Usuario usuario) {
        Terminal.imprimirTitulo("Removendo dispositivo");

        ObjectId dispositivoId = Terminal.lerId(scanner);

        Terminal.imprimirMensagem("O dispositivo e todos os seus dados associados serao removidos.");

        if (!Terminal.lerConfirmacao(scanner, "Confirma a remocao do dispositivo (S/N)? ")) {
            Terminal.imprimirMensagem("Remocao cancelada.");
            return;
        }

        try {
            if (sistema.removerDispositivo(usuario.getId(), dispositivoId)) {
                Terminal.imprimirMensagem("Dispositivo removido com sucesso.");
                return;
            }
        } catch (RuntimeException e) {
            Terminal.imprimirMensagemErro(e.getMessage());
        }

        Terminal.imprimirMensagemErro("Nao foi possivel concluir a remocao do dispositivo.");
        Terminal.imprimirMensagem("Alguns dados podem ter sido removidos.");
    }

    private static void registrarTelemetria(Scanner scanner, SistemaTelemetria sistema, Usuario usuario) {
        Terminal.imprimirTitulo("Registrando telemetria");

        ObjectId dispositivoId = Terminal.lerId(scanner);

        double temperatura = Terminal.lerDouble(scanner, "Temperatura: ");
        double umidade = Terminal.lerDouble(scanner, "Umidade: ");
        double iluminacao = Terminal.lerDouble(scanner, "Iluminacao: ");
        double ruido = Terminal.lerDouble(scanner, "Ruido em decibeis: ");

        RegistroTelemetria registro = sistema.registrarMudancaTelemetria(
                usuario.getId(), dispositivoId, temperatura, umidade, iluminacao, ruido);

        if (registro == null) Terminal.imprimirMensagemErro("Nao foi possivel registrar a telemetria.");
        else Terminal.imprimirMensagem("Telemetria registrada com sucesso.");
    }

    private static void consultarHistorico(Scanner scanner, SistemaTelemetria sistema, Usuario usuario) {
        Terminal.imprimirTitulo("Consultando historico");

        ObjectId dispositivoId = Terminal.lerId(scanner);

        LocalDate diaInicial = Terminal.lerData(scanner, "Data inicial (AAAA-MM-DD): ");
        LocalDate diaFinal = Terminal.lerData(scanner, "Data final (AAAA-MM-DD): ");

        ZoneId zona = ZoneId.systemDefault();

        Date inicio = Date.from(diaInicial.atStartOfDay(zona).toInstant());
        Date fim = Date.from(diaFinal.plusDays(1).atStartOfDay(zona).toInstant().minusMillis(1));

        List<RegistroTelemetria> registros = sistema.consultarHistorico(usuario.getId(), dispositivoId, inicio, fim);

        if (registros == null) {
            Terminal.imprimirMensagemErro("Dispositivo ou periodo invalido.");
        } else if (registros.isEmpty()) {
            Terminal.imprimirMensagem("Nenhum registro encontrado.");
        } else {
            for (RegistroTelemetria registro : registros) {
                Terminal.imprimirTelemetria(registro);
            }
        }
    }

    private static void atualizarEstado(Scanner scanner, SistemaTelemetria sistema, Usuario usuario) {
        Terminal.imprimirTitulo("Atualizando estado");

        ObjectId dispositivoId = Terminal.lerId(scanner);

        boolean online = Terminal.lerEstado(scanner);

        String statusTemperatura = Terminal.lerStatus(scanner, "Sensor de temperatura (OK/ERRO): ");
        String statusUmidade = Terminal.lerStatus(scanner, "Sensor de umidade (OK/ERRO): ");
        String statusIluminacao = Terminal.lerStatus(scanner, "Sensor de iluminacao (OK/ERRO): ");
        String statusRuido = Terminal.lerStatus(scanner, "Sensor de ruido (OK/ERRO): ");

        boolean atualizado = sistema.atualizarEstado(
                usuario.getId(), dispositivoId, online, statusTemperatura, statusUmidade, statusIluminacao, statusRuido);

        if (atualizado) Terminal.imprimirMensagem("Estado atualizado com sucesso.");
        else Terminal.imprimirMensagemErro("Nao foi possivel atualizar o estado.");
    }

    private static void consultarStatus(SistemaTelemetria sistema, Usuario usuario) {
        Terminal.imprimirTitulo("Status dos meus dispositivos");

        List<Dispositivo> dispositivos = sistema.listarDispositivos(usuario.getId());

        if (dispositivos.isEmpty()) {
            Terminal.imprimirMensagem("Nenhum dispositivo cadastrado.");
            return;
        }

        for (Dispositivo dispositivo : dispositivos) {
            Terminal.imprimirMensagem("Dispositivo: " + dispositivo.getNome());
            Terminal.imprimirMensagem("ID: " + dispositivo.getId());

            EstadoDispositivo estado = sistema.consultarEstado(usuario.getId(), dispositivo.getId());

            if (estado == null) {
                Terminal.imprimirMensagem("Sem informacoes de monitoramento.");
            } else {
                Terminal.imprimirEstado(estado);
            }
        }
    }
}
