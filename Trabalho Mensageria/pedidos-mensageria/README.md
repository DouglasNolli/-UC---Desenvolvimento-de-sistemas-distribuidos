# Sistema de Pedidos com RabbitMQ

Spring Boot + REST + RabbitMQ com processamento assíncrono.

```
Cliente ── POST /pedidos ──> Pedido API ──> pedidos.exchange (TOPIC)
                                                  │  routing key: pedido.criado
                       ┌──────────────────────────┼──────────────────────────┐
                       v                          v                          v
                 estoque.queue             pagamento.queue           notificacao.queue
               Estoque Consumer          Pagamento Consumer       Notificação Consumer

          mensagem inválida ──> pedidos.dlx ──> pedidos.dlq
```

## Requisitos do trabalho

| Requisito | Como foi feito |
|---|---|
| Cadastro de pedido | `POST /pedidos` |
| Publicação do evento | API publica na exchange com a routing key `pedido.criado` |
| Consumidores | `EstoqueConsumer`, `PagamentoConsumer`, `NotificacaoConsumer` |
| Exchange TOPIC | `pedidos.exchange` |
| Routing keys | `pedido.criado` (estoque e pagamento) e `pedido.*` (notificação) |
| Três filas | `estoque.queue`, `pagamento.queue`, `notificacao.queue` |
| Monitoramento | RabbitMQ Management: http://localhost:15672 |
| Mensagens inválidas | API responde 400; o consumidor rejeita e a mensagem vai para `pedidos.dlq` |

## 1. Instalação (uma vez só)

1. **Java 21**
2. **Erlang**: `winget install -e --id Erlang.ErlangOTP`
3. **RabbitMQ**: instalador `.exe` em https://github.com/rabbitmq/rabbitmq-server/releases
4. **Ativar o painel**: abra o PowerShell **como administrador** e rode:

```powershell
Copy-Item C:\Windows\System32\config\systemprofile\.erlang.cookie $env:USERPROFILE\.erlang.cookie -Force
$env:ERLANG_HOME = "C:\Program Files\Erlang OTP"
cd "C:\Program Files\RabbitMQ Server\rabbitmq_server-4.4.1\sbin"
.\rabbitmq-plugins.bat enable rabbitmq_management
```

Pronto: abra http://localhost:15672 (usuário `guest`, senha `guest`).

## 2. Rodar a aplicação

```powershell
cd "Trabalho Mensageria\pedidos-mensageria"
.\mvnw.cmd spring-boot:run
```

A aplicação sobe em http://localhost:8080 e cria a exchange e as filas sozinha.

## 3. Testar

Abra o arquivo [requisicoes.http](requisicoes.http) no VS Code e clique em **Send Request**
em cada teste.

| # | Teste | Resposta | O que aparece no console |
|---|---|---|---|
| 1 | Pedido válido | `202` | Os 3 consumidores processam o pedido |
| 2 | Pedido com campos vazios | `400` | Nada (a API barra antes de publicar) |
| 3 | Mensagem com quantidade negativa | `202` | `Mensagem invalida enviada para a DLQ` (3x) |
| 4 | Mensagem que não é JSON | `202` | Aviso do Spring de erro de conversão |

Saída esperada do teste 1:

```
[API] Pedido 1 publicado em pedidos.exchange
[ESTOQUE] Reservando 2x Notebook (pedido 1)
[PAGAMENTO] Cobrando R$ 3500.0 de Maria (pedido 1)
[NOTIFICACAO] Enviando e-mail para Maria: seu pedido 1 foi recebido!
```

> Os testes 3 e 4 usam `POST /pedidos/invalido`, que existe só para teste: ele manda o texto
> direto para o RabbitMQ sem validar, simulando uma mensagem ruim vinda de outro sistema.

## 4. Ver no painel (http://localhost:15672)

- **Exchanges → pedidos.exchange**: tipo `topic` e as routing keys de cada fila.
- **Queues and Streams**: as 4 filas, cada fila de serviço com 1 consumidor.
- **pedidos.dlq → Get messages**: as mensagens inválidas. Cada teste 3 ou 4 adiciona 3
  mensagens, uma por consumidor.

## Como funciona a mensagem inválida

O consumidor valida a mensagem. Se ela estiver errada, ele a **rejeita sem devolver para a fila**
(assim não fica em loop). Como toda fila foi criada com uma *dead letter exchange*, o RabbitMQ
move a mensagem rejeitada para a fila `pedidos.dlq`.

## Arquivos principais

| Arquivo | O que faz |
|---|---|
| `PedidoController.java` | Recebe o pedido e publica o evento |
| `RabbitConfig.java` | Cria exchange, filas, routing keys e DLQ |
| `*Consumer.java` | Os 3 consumidores |
| `Validador.java` | Rejeita mensagens inválidas para a DLQ |
| `Pedido.java` | Dados do pedido e regras de validação |
