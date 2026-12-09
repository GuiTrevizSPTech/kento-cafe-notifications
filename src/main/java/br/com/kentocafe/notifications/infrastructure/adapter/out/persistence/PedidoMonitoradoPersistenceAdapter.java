package br.com.kentocafe.notifications.infrastructure.adapter.out.persistence;

import br.com.kentocafe.notifications.application.port.out.PedidoMonitoradoRepository;
import br.com.kentocafe.notifications.domain.model.PedidoMonitorado;
import br.com.kentocafe.notifications.domain.model.StatusMonitoramento;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
class PedidoMonitoradoPersistenceAdapter implements PedidoMonitoradoRepository {

    private final PedidoMonitoradoJpaRepository jpa;

    PedidoMonitoradoPersistenceAdapter(PedidoMonitoradoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<PedidoMonitorado> buscarPorId(Long pedidoId) {
        return jpa.findById(pedidoId).map(this::paraDominio);
    }

    @Override
    public void salvar(PedidoMonitorado pedido) {
        jpa.save(paraEntidade(pedido));
    }

    @Override
    public List<PedidoMonitorado> buscarEmAndamentoComPrazoVencido(Instant agora) {
        return jpa.findByStatusAndPrazoLimiteBefore(StatusMonitoramento.EM_ANDAMENTO, agora)
                .stream().map(this::paraDominio).toList();
    }

    private PedidoMonitorado paraDominio(PedidoMonitoradoEntity e) {
        return PedidoMonitorado.reconstituir(e.pedidoId, e.nomeCliente, e.criadoEm, e.totalUnidades,
                e.prazoLimite, e.status, e.atrasadoEm, e.finalizadoEm);
    }

    private PedidoMonitoradoEntity paraEntidade(PedidoMonitorado p) {
        PedidoMonitoradoEntity e = new PedidoMonitoradoEntity();
        e.pedidoId = p.getPedidoId();
        e.nomeCliente = p.getNomeCliente();
        e.criadoEm = p.getCriadoEm();
        e.totalUnidades = p.getTotalUnidades();
        e.prazoLimite = p.getPrazoLimite();
        e.status = p.getStatus();
        e.atrasadoEm = p.getAtrasadoEm();
        e.finalizadoEm = p.getFinalizadoEm();
        return e;
    }
}
