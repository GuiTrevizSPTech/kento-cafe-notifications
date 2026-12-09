package br.com.kentocafe.notifications.infrastructure.adapter.in.messaging;

import java.time.Instant;
import java.util.UUID;

/**
 * Contrato publicado pelo backend (exchange cafeteria.pedidos).
 * Campos que não se aplicam ao tipo do evento chegam null.
 */
public record PedidoEventoMessage(
        UUID eventId,
        Tipo tipo,
        Instant ocorridoEm,
        Long pedidoId,
        String nomeCliente,
        Instant dtHrPedido,
        Instant dtHrPronto,
        Integer quantidadeItens,
        Integer totalUnidades) {

    public enum Tipo { PEDIDO_CRIADO, PEDIDO_CONCLUIDO, PEDIDO_CANCELADO }
}
