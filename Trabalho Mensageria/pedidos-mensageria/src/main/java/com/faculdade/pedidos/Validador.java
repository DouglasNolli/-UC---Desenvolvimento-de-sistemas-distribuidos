package com.faculdade.pedidos;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;

public class Validador {

	// Rejeita a mensagem sem recolocar na fila -> o RabbitMQ manda para a DLQ (pedidos.dlq)
	public static void validar(Pedido pedido, String consumidor) {
		String erro = pedido.id() == null ? "id e obrigatorio" : pedido.erroValidacao();
		if (erro != null) {
			System.out.println("[" + consumidor + "] Mensagem invalida enviada para a DLQ: " + erro);
			throw new AmqpRejectAndDontRequeueException(erro);
		}
	}
}
