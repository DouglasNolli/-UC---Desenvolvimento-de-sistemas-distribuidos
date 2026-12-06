package com.faculdade.pedidos;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PagamentoConsumer {

	@RabbitListener(queues = RabbitConfig.FILA_PAGAMENTO)
	public void receber(Pedido pedido) {
		Validador.validar(pedido, "PAGAMENTO");
		System.out.println("[PAGAMENTO] Cobrando R$ " + pedido.valor() + " de " + pedido.cliente()
				+ " (pedido " + pedido.id() + ")");
	}
}
