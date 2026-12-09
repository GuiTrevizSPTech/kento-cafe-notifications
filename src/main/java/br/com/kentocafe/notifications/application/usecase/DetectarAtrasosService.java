package br.com.kentocafe.notifications.application.usecase;

import br.com.kentocafe.notifications.application.port.in.DetectarAtrasosUseCase;
import br.com.kentocafe.notifications.application.port.out.PedidoMonitoradoRepository;
import br.com.kentocafe.notifications.application.port.out.PublicadorDeAtraso;
import br.com.kentocafe.notifications.domain.event.PedidoAtrasado;
import br.com.kentocafe.notifications.domain.model.PedidoMonitorado;

import java.time.Clock;
import java.time.Instant;

public class DetectarAtrasosService implements DetectarAtrasosUseCase {

    private final PedidoMonitoradoRepository repository;
    private final PublicadorDeAtraso publicador;
    private final Clock clock;

    public DetectarAtrasosService(PedidoMonitoradoRepository repository,
                                  PublicadorDeAtraso publicador, Clock clock) {
        this.repository = repository;
        this.publicador = publicador;
        this.clock = clock;
    }

    @Override
    public int executar() {
        Instant agora = clock.instant();
        int marcados = 0;
        for (PedidoMonitorado pedido : repository.buscarEmAndamentoComPrazoVencido(agora)) {
            if (pedido.marcarComoAtrasado(agora)) {
                repository.salvar(pedido);
                publicador.publicar(PedidoAtrasado.de(pedido));
                marcados++;
            }
        }
        return marcados;
    }
}
