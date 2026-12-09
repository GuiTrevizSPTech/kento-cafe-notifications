package br.com.kentocafe.notifications.domain.event;

import br.com.kentocafe.notifications.domain.model.PedidoMonitorado;

import java.time.Instant;

public record PedidoAtrasado(Long pedidoId, String nomeCliente, Instant criadoEm,
                             Instant prazoLimite, Instant atrasadoEm, int totalUnidades) {

    public static PedidoAtrasado de(PedidoMonitorado p) {
        return new PedidoAtrasado(p.getPedidoId(), p.getNomeCliente(), p.getCriadoEm(),
                p.getPrazoLimite(), p.getAtrasadoEm(), p.getTotalUnidades());
    }
}
