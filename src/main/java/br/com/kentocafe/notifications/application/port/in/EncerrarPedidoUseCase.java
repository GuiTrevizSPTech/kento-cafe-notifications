package br.com.kentocafe.notifications.application.port.in;

import java.time.Instant;

public interface EncerrarPedidoUseCase {

    void concluir(Long pedidoId, Instant quando);

    void cancelar(Long pedidoId, Instant quando);
}
