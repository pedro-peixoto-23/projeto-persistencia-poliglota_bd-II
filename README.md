# Monitoramento Telemétrico — Aplicação Laranja

Projeto desenvolvido para a disciplina de Banco de Dados II, utilizando Java, Gradle e três bancos de dados NoSQL: MongoDB, Apache Cassandra e Riak KV.

A aplicação permite cadastrar usuários e dispositivos, registrar e consultar o histórico de telemetria e acompanhar o estado dos dispositivos e de seus sensores. As operações são simuladas por meio de um menu no terminal.

## Agregados

| Agregado | Banco de dados | Descrição |
|---|---|---|
| `Usuario` | MongoDB | Conta do usuário, com e-mail e hash da senha. |
| `Dispositivo` | MongoDB | Nome, descrição, localização geográfica e identificação do proprietário. |
| `RegistroTelemetria` | Cassandra | Histórico de temperatura, umidade, iluminação e ruído em decibéis, com data e hora. |
| `EstadoDispositivo` | Riak | Estado online/offline do dispositivo e status de cada sensor (OK ou ERRO). |

## Configuração dos bancos de dados

| Banco | Endereço | Porta | Armazenamento |
|---|---|---|---|
| MongoDB | `localhost` | `27017` | Banco `telemetria`, coleções `usuarios` e `dispositivos` |
| Cassandra | `localhost` | `9042` | Keyspace `telemetria`, tabela `registros_telemetria` |
| Riak KV | `127.0.0.1` | `8087` | Bucket `estado_dispositivo`, tipo `default` |

- **MongoDB:** índices em `_id`, `email` (único) e `usuarioId` nas respectivas coleções.
- **Cassandra:** datacenter `datacenter1`, fator de replicação local 1, chave de partição `(dispositivo_id, dia_utc)` e chaves de agrupamento `(data_hora, evento_id)`.
- **Riak:** o identificador do dispositivo é utilizado como chave. A porta `8098` pode ser utilizada para consultas pela API HTTP; a aplicação Java utiliza a porta `8087`.

## Como executar

### 1. Pré-requisitos

- JDK 21.
- MongoDB, Cassandra e Riak em execução nas portas indicadas acima.
- Docker com as imagens dos bancos.

### 2. Iniciar os bancos de dados

É necessário que os três bancos de dados estejam em execução no Docker. Para criar os containers, basta executar os 
comandos abaixo:

```bash
docker run -d --name mongodb -p 127.0.0.1:27017:27017 mongodb/mongodb-community-server:latest
docker run -d --name cassandra-cluster -p 127.0.0.1:9042:9042 cassandra:latest
docker run -d --name riak-node -p 127.0.0.1:8087:8087 -p 127.0.0.1:8098:8098 basho/riak-kv:latest
```

### 3. Executar a aplicação

**Windows:**

```bat
.\gradlew.bat run --console=plain
```

**Linux/macOS:**

```bash
./gradlew run --console=plain
```

Após a inicialização, selecione a opção `1.1` para criar uma conta e `1.2` para fazer login. A partir do menu interno, será possível cadastrar dispositivos, registrar telemetria, consultar o histórico, atualizar e consultar estados e realizar remoções.

## Remoção de dados

Ao remover um dispositivo, a aplicação exclui seu histórico no Cassandra, seu estado no Riak e, por último, seu cadastro no MongoDB. Na remoção de uma conta, todos os seus dispositivos são removidos antes da conta.
