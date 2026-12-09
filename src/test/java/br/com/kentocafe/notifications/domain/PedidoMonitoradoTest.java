package br.com.kentocafe.notifications.domain;

import br.com.kentocafe.notifications.domain.model.PedidoMonitorado;
import br.com.kentocafe.notifications.domain.model.StatusMonitoramento;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PedidoMonitoradoTest {

    private static final Instant T0 = Instant.parse("2026-11-28T12:00:00Z");

    private PedidoMonitorado pedido() {
        return PedidoMonitorado.iniciar(1L, "Ana", T0, 2, Duration.ofMinutes(7));
    }

    @Test
    void naoAtrasaAntesDoPrazo() {
        assertFalse(pedido().marcarComoAtrasado(T0.plus(Duration.ofMinutes(7)))); // exatamente no limite
    }

    @Test
    void atrasaDepoisDoPrazoEUmaVezSo() {
        PedidoMonitorado p = pedido();
        assertTrue(p.marcarComoAtrasado(T0.plus(Duration.ofMinutes(8))));
        assertEquals(StatusMonitoramento.ATRASADO, p.getStatus());
        assertFalse(p.marcarComoAtrasado(T0.plus(Duration.ofMinutes(9))));
    }

    @Test
    void pedidoConcluidoNaoAtrasa() {
        PedidoMonitorado p = pedido();
        assertTrue(p.concluir(T0.plus(Duration.ofMinutes(5))));
        assertFalse(p.marcarComoAtrasado(T0.plus(Duration.ofMinutes(20))));
    }

    @Test
    void pedidoAtrasadoPodeSerConcluido() {
        PedidoMonitorado p = pedido();
        p.marcarComoAtrasado(T0.plus(Duration.ofMinutes(8)));
        assertTrue(p.concluir(T0.plus(Duration.ofMinutes(10))));
        assertEquals(StatusMonitoramento.CONCLUIDO, p.getStatus());
    }

    @Test
    void eventoDuplicadoDeEncerramentoEhIgnorado() {
        PedidoMonitorado p = pedido();
        assertTrue(p.cancelar(T0.plus(Duration.ofMinutes(1))));
        assertFalse(p.concluir(T0.plus(Duration.ofMinutes(2))));
        assertEquals(StatusMonitoramento.CANCELADO, p.getStatus());
    }
}
