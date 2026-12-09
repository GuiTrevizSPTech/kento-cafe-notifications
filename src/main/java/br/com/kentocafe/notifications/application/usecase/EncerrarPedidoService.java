package br.com.kentocafe.notifications.application.usecase;

import br.com.kentocafe.notifications.application.port.in.EncerrarPedidoUseCase;
import br.com.kentocafe.notifications.application.port.out.PedidoMonitoradoRepository;

import java.time.Instant;

public class EncerrarPedidoService implements EncerrarPedidoUseCase {

    private final PedidoMonitoradoRepository repository;

    public EncerrarPedidoService(PedidoMonitoradoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void concluir(Long pedidoId, Instant quando) {
        repository.buscarPorId(pedidoId).ifPresent(p -> {
            if (p.concluir(quando)) repository.salvar(p);
        });
    }

    @Override
    public void cancelar(Long pedidoId, Instant quando) {
        repository.buscarPorId(pedidoId).ifPresent(p -> {
            if (p.cancelar(quando)) repository.salvar(p);
        });
    }
}
