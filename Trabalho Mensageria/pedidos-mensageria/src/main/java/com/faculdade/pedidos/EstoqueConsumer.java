package com.faculdade.pedidos;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EstoqueConsumer {

	@RabbitListener(queues = RabbitConfig.FILA_ESTOQUE)
	public void receber(Pedido pedido) {
		Validador.validar(pedido, "ESTOQUE");
		System.out.println("[ESTOQUE] Reservando " + pedido.quantidade() + "x " + pedido.produto()
				+ " (pedido " + pedido.id() + ")");
	}
}
