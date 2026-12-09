package br.com.kentocafe.notifications.application.usecase;

import br.com.kentocafe.notifications.application.port.in.RegistrarPedidoUseCase;
import br.com.kentocafe.notifications.application.port.out.PedidoMonitoradoRepository;
import br.com.kentocafe.notifications.domain.model.PedidoMonitorado;
import br.com.kentocafe.notifications.domain.service.PoliticaPrazoPreparo;

public class RegistrarPedidoService implements RegistrarPedidoUseCase {

    private final PedidoMonitoradoRepository repository;
    private final PoliticaPrazoPreparo politica;

    public RegistrarPedidoService(PedidoMonitoradoRepository repository, PoliticaPrazoPreparo politica) {
        this.repository = repository;
        this.politica = politica;
    }

    @Override
    public void executar(Comando c) {
        if (repository.buscarPorId(c.pedidoId()).isPresent()) {
            return; // mensagem duplicada (entrega at-least-once)
        }
        PedidoMonitorado pedido = PedidoMonitorado.iniciar(
                c.pedidoId(), c.nomeCliente(), c.criadoEm(), c.totalUnidades(),
                politica.calcular(c.totalUnidades()));
        repository.salvar(pedido);
    }
}
