package com.faculdade.pedidos;

public record Pedido(Long id, String cliente, String produto, Integer quantidade, Double valor) {

	// Retorna a mensagem de erro, ou null se o pedido for válido
	public String erroValidacao() {
		if (cliente == null || cliente.isBlank()) return "cliente e obrigatorio";
		if (produto == null || produto.isBlank()) return "produto e obrigatorio";
		if (quantidade == null || quantidade <= 0) return "quantidade deve ser maior que zero";
		if (valor == null || valor <= 0) return "valor deve ser maior que zero";
		return null;
	}
}
