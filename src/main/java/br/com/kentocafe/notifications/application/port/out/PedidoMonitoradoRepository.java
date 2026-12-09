package br.com.kentocafe.notifications.application.port.out;

import br.com.kentocafe.notifications.domain.model.PedidoMonitorado;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PedidoMonitoradoRepository {

    Optional<PedidoMonitorado> buscarPorId(Long pedidoId);

    void salvar(PedidoMonitorado pedido);

    /** Pedidos EM_ANDAMENTO cujo prazo limite já passou em relação a {@code agora}. */
    List<PedidoMonitorado> buscarEmAndamentoComPrazoVencido(Instant agora);
}
