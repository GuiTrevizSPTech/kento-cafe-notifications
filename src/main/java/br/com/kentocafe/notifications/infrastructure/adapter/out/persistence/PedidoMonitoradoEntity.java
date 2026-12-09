package br.com.kentocafe.notifications.infrastructure.adapter.out.persistence;

import br.com.kentocafe.notifications.domain.model.StatusMonitoramento;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Entity;

import java.time.Instant;

@Entity
@Table(name = "pedido_monitorado",
        indexes = @Index(name = "idx_pm_status_prazo", columnList = "status, prazo_limite"))
class PedidoMonitoradoEntity {

    @Id
    @Column(name = "pedido_id")
    Long pedidoId; // mesmo id do pedido no backend (sem auto-incremento)

    @Column(name = "nome_cliente", length = 45)
    String nomeCliente;

    @Column(name = "criado_em", nullable = false)
    Instant criadoEm;

    @Column(name = "total_unidades", nullable = false)
    int totalUnidades;

    @Column(name = "prazo_limite", nullable = false)
    Instant prazoLimite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    StatusMonitoramento status;

    @Column(name = "atrasado_em")
    Instant atrasadoEm;

    @Column(name = "finalizado_em")
    Instant finalizadoEm;

    protected PedidoMonitoradoEntity() { }
}
