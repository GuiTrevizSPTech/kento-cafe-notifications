package br.com.kentocafe.notifications.application.port.in;

import java.time.Instant;

public interface RegistrarPedidoUseCase {

    void executar(Comando comando);

    record Comando(Long pedidoId, String nomeCliente, Instant criadoEm, int totalUnidades) { }
}
