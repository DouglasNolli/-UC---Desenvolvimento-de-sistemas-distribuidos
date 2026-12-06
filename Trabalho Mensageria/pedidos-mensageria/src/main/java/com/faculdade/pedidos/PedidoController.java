package com.faculdade.pedidos;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

	private final RabbitTemplate rabbitTemplate;
	private final AtomicLong sequencia = new AtomicLong();

	public PedidoController(RabbitTemplate rabbitTemplate) {
		this.rabbitTemplate = rabbitTemplate;
	}

	// Cadastro do pedido + publicação do evento "pedido.criado"
	@PostMapping
	public ResponseEntity<?> criar(@RequestBody Pedido body) {
		String erro = body.erroValidacao();
		if (erro != null) {
			return ResponseEntity.badRequest().body(Map.of("erro", erro));
		}

		Pedido pedido = new Pedido(sequencia.incrementAndGet(), body.cliente(), body.produto(),
				body.quantidade(), body.valor());

		rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY_PEDIDO_CRIADO, pedido);
		System.out.println("[API] Pedido " + pedido.id() + " publicado em " + RabbitConfig.EXCHANGE);

		// 202: o pedido foi aceito e será processado de forma assíncrona
		return ResponseEntity.accepted().body(pedido);
	}

	// Só para teste: publica o corpo cru direto na exchange, sem validar,
	// para demonstrar o tratamento de mensagens inválidas pelos consumidores.
	@PostMapping("/invalido")
	public ResponseEntity<?> publicarInvalido(@RequestBody String corpo) {
		MessageProperties props = new MessageProperties();
		props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
		rabbitTemplate.send(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY_PEDIDO_CRIADO,
				new Message(corpo.getBytes(), props));
		return ResponseEntity.accepted().body(Map.of("publicado", corpo));
	}
}
