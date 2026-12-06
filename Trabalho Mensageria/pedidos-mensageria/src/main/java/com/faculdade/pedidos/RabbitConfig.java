package com.faculdade.pedidos;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

	public static final String EXCHANGE = "pedidos.exchange";
	public static final String ROUTING_KEY_PEDIDO_CRIADO = "pedido.criado";

	public static final String FILA_ESTOQUE = "estoque.queue";
	public static final String FILA_PAGAMENTO = "pagamento.queue";
	public static final String FILA_NOTIFICACAO = "notificacao.queue";

	// Mensagens inválidas (rejeitadas pelos consumidores) vão para cá
	public static final String DLX = "pedidos.dlx";
	public static final String DLQ = "pedidos.dlq";

	@Bean
	TopicExchange pedidosExchange() {
		return new TopicExchange(EXCHANGE);
	}

	@Bean
	DirectExchange deadLetterExchange() {
		return new DirectExchange(DLX);
	}

	@Bean
	Queue filaEstoque() {
		return filaComDlq(FILA_ESTOQUE);
	}

	@Bean
	Queue filaPagamento() {
		return filaComDlq(FILA_PAGAMENTO);
	}

	@Bean
	Queue filaNotificacao() {
		return filaComDlq(FILA_NOTIFICACAO);
	}

	@Bean
	Queue deadLetterQueue() {
		return QueueBuilder.durable(DLQ).build();
	}

	// Routing keys: estoque e pagamento só querem "pedido.criado";
	// notificação usa o curinga "pedido.*" e receberia qualquer evento de pedido.
	@Bean
	Binding bindingEstoque() {
		return BindingBuilder.bind(filaEstoque()).to(pedidosExchange()).with("pedido.criado");
	}

	@Bean
	Binding bindingPagamento() {
		return BindingBuilder.bind(filaPagamento()).to(pedidosExchange()).with("pedido.criado");
	}

	@Bean
	Binding bindingNotificacao() {
		return BindingBuilder.bind(filaNotificacao()).to(pedidosExchange()).with("pedido.*");
	}

	@Bean
	Binding bindingDlq() {
		return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(DLQ);
	}

	// Envia e recebe os objetos como JSON
	@Bean
	MessageConverter jsonMessageConverter() {
		return new JacksonJsonMessageConverter();
	}

	private Queue filaComDlq(String nome) {
		return QueueBuilder.durable(nome)
				.deadLetterExchange(DLX)
				.deadLetterRoutingKey(DLQ)
				.build();
	}
}
