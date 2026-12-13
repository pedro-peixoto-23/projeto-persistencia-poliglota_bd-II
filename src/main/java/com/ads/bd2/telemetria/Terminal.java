package com.ads.bd2.telemetria;

import com.ads.bd2.telemetria.modelo.Dispositivo;
import com.ads.bd2.telemetria.modelo.EstadoDispositivo;
import com.ads.bd2.telemetria.modelo.RegistroTelemetria;
import com.ads.bd2.telemetria.modelo.Usuario;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Terminal {

    // Impressão de menu

    public static void imprimirMenuConta() {
        System.out.println("------------------ Monitoramento Telemetrico ------------------");
        System.out.println("- 1.1 - criar conta (MongoDB)                                  ");
        System.out.println("- 1.2 - fazer login (MongoDB)                                  ");
        System.out.println("-   0 - encerrar programa                                      ");
        System.out.println("---------------------------------------------------------------");
    }

    public static void imprimirMenuInternoDispositivo(Usuario usuario) {
        System.out.println("------------------ Monitoramento Telemetrico ------------------");
        System.out.printf("- Usuario atual: %s%n", usuario.getEmail());
        System.out.println("- 1.3 - remover minha conta (MongoDB, Cassandra e Riak)        ");
        System.out.println("- 2.1 - cadastrar dispositivo (MongoDB)                        ");
        System.out.println("- 2.2 - listar meus dispositivos (MongoDB)                     ");
        System.out.println("- 2.3 - remover dispositivo (MongoDB, Cassandra e Riak)        ");
        System.out.println("- 3.1 - registrar mudanca de telemetria (MongoDB e Cassandra)  ");
        System.out.println("- 3.2 - consultar historico (MongoDB e Cassandra)              ");
        System.out.println("- 4.1 - atualizar estado do dispositivo (MongoDB e Riak)       ");
        System.out.println("- 4.2 - consultar status dos meus dispositivos (MongoDB e Riak)");
        System.out.println("-   5 - logout                                                 ");
        System.out.println("-   0 - encerrar programa                                      ");
        System.out.println("---------------------------------------------------------------");
    }


    // Impressão de informações do dispositivo

    public static void imprimirDispositivo(Dispositivo dispositivo) {
        System.out.println("---------------------------------------------------------------");
        System.out.println("---- Informacoes do dispositivo                    ");
        System.out.printf("- id:        %s%n", dispositivo.getId());
        System.out.printf("- nome:      %s%n", dispositivo.getNome());
        System.out.printf("- descricao: %s%n", dispositivo.getDescricao());
        System.out.printf("- latitude:  %.6f%n", dispositivo.getLocalizacao().getLatitude());
        System.out.printf("- longitude: %.6f%n", dispositivo.getLocalizacao().getLongitude());
        System.out.println("---------------------------------------------------------------");
    }

    public static void imprimirTelemetria(RegistroTelemetria registro) {
        System.out.println("---------------------------------------------------------------");
        System.out.println("---- Informacoes de telemetria                     ");
        System.out.printf("- data:        %s%n", registro.getDataHora());
        System.out.printf("- temperatura: %.2f%n", registro.getTemperatura());
        System.out.printf("- umidade:     %.2f%n", registro.getUmidade());
        System.out.printf("- iluminacao:  %.2f%n", registro.getIluminacao());
        System.out.printf("- ruido:       %.2f dB%n", registro.getRuidoDecibeis());
        System.out.println("---------------------------------------------------------------");
    }

    public static void imprimirEstado(EstadoDispositivo estado) {
        System.out.println("---------------------------------------------------------------");
        System.out.println("---- Estado do dispositivo                         ");
        System.out.printf("- estado:      %s%n", (estado.isOnline() ? "ONLINE" : "OFFLINE"));
        System.out.println("---- Status do dispositivo " + (estado.isOnline() ? "(live)" : "(previo)"));
        System.out.printf("- sensor de temperatura: %s%n", estado.getStatusTemperatura());
        System.out.printf("- sensor de umidade:     %s%n", estado.getStatusUmidade());
        System.out.printf("- sensor de iluminacao:  %s%n", estado.getStatusIluminacao());
        System.out.printf("- sensor de ruido:       %s%n", estado.getStatusRuido());
        System.out.println("---------------------------------------------------------------");
    }


    // Métodos de leitura

    public static String lerTexto(Scanner scanner, String mensagem) {
        System.out.print("- " + mensagem);
        return scanner.nextLine();
    }

    public static double lerDouble(Scanner scanner, String mensagem) {
        while (true) {
            try {
                String texto = lerTexto(scanner, mensagem).replace(',', '.');
                double valor = Double.parseDouble(texto);

                if (Double.isFinite(valor)) {
                    return valor;
                }

                throw new NumberFormatException();
            } catch (NumberFormatException e) {
                imprimirMensagemErro("Valor numerico invalido");
            }
        }
    }

    public static ObjectId lerId(Scanner scanner) {
        while (true) {
            String id = lerTexto(scanner, "ID do dispositivo: ").trim();

            if (ObjectId.isValid(id)) {
                return new ObjectId(id);
            }

            imprimirMensagemErro("ID invalido!");
        }
    }

    public static LocalDate lerData(Scanner scanner, String mensagem) {
        while (true) {
            try {
                return LocalDate.parse(lerTexto(scanner, mensagem));
            } catch (DateTimeParseException e) {
                imprimirMensagemErro("Data invalida!");
            }
        }
    }

    public static String lerStatus(Scanner scanner, String mensagem) {
        while (true) {
            String status = lerTexto(scanner, mensagem).trim().toUpperCase();

            if (status.equals("OK") || status.equals("ERRO")) {
                return status;
            }

            imprimirMensagemErro("Status invalido! Informe OK ou ERRO.");
        }
    }

    public static boolean lerEstado(Scanner scanner) {
        imprimirMensagem("1 - Online ou 2 - Offline");

        while (true) {
            String opcao = lerTexto(scanner, "Estado: ").trim();

            if (opcao.equals("1")) {
                return true;
            }

            if (opcao.equals("2")) {
                return false;
            }

            imprimirMensagemErro("Estado invalido! Informe 1 ou 2.");
        }
    }

    public static boolean lerConfirmacao(Scanner scanner, String mensagem) {
        while (true) {
            String confirmacao = lerTexto(scanner, mensagem).trim().toUpperCase();

            if (confirmacao.equals("S")) {
                return true;
            }

            if (confirmacao.equals("N")) {
                return false;
            }

            imprimirMensagemErro("Confirmacao invalida! Informe S ou N.");
        }
    }

    // Metodos de escrita

    public static void imprimirMensagemErro(String mensagem) {
        System.out.println("- ERRO: " + mensagem);
    }

    public static void imprimirMensagem(String mensagem) {
        System.out.println("- " + mensagem);
    }

    public static void imprimirTitulo(String titulo) {
        System.out.println("\n-- " + titulo + " --");
    }
}