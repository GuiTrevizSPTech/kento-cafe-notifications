package br.com.kentocafe.notifications.infrastructure.adapter.out.messaging;

import java.time.Instant;
import java.util.UUID;

/** Contrato publicado pelo monitor (routing key pedido.atrasado). */
public record PedidoAtrasadoMessage(
        UUID eventId,
        String tipo,
        Instant ocorridoEm,
        Long pedidoId,
        Instant prazoLimite,
        int totalUnidades) {
}
