package br.com.kentocafe.notifications.infrastructure.adapter.out.persistence;

import br.com.kentocafe.notifications.domain.model.StatusMonitoramento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

interface PedidoMonitoradoJpaRepository extends JpaRepository<PedidoMonitoradoEntity, Long> {

    List<PedidoMonitoradoEntity> findByStatusAndPrazoLimiteBefore(StatusMonitoramento status, Instant limite);
}
