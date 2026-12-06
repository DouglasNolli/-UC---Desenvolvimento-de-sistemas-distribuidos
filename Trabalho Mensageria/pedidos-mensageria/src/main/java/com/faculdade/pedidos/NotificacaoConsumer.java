package com.faculdade.pedidos;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificacaoConsumer {

	@RabbitListener(queues = RabbitConfig.FILA_NOTIFICACAO)
	public void receber(Pedido pedido) {
		Validador.validar(pedido, "NOTIFICACAO");
		System.out.println("[NOTIFICACAO] Enviando e-mail para " + pedido.cliente()
				+ ": seu pedido " + pedido.id() + " foi recebido!");
	}
}
