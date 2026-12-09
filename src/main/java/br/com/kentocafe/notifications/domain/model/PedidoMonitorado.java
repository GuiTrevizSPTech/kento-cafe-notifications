package br.com.kentocafe.notifications.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Visão do pedido do ponto de vista do monitor: só o necessário para saber se está atrasado.
 * Não conhece RabbitMQ, JPA nem o modelo do backend.
 */
public class PedidoMonitorado {

    private final Long pedidoId;
    private final String nomeCliente;
    private final Instant criadoEm;
    private final int totalUnidades;
    private final Instant prazoLimite;
    private StatusMonitoramento status;
    private Instant atrasadoEm;
    private Instant finalizadoEm;

    private PedidoMonitorado(Long pedidoId, String nomeCliente, Instant criadoEm, int totalUnidades,
                             Instant prazoLimite, StatusMonitoramento status,
                             Instant atrasadoEm, Instant finalizadoEm) {
        this.pedidoId = Objects.requireNonNull(pedidoId, "pedidoId");
        this.nomeCliente = nomeCliente;
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm");
        this.totalUnidades = totalUnidades;
        this.prazoLimite = Objects.requireNonNull(prazoLimite, "prazoLimite");
        this.status = Objects.requireNonNull(status, "status");
        this.atrasadoEm = atrasadoEm;
        this.finalizadoEm = finalizadoEm;
    }

    public static PedidoMonitorado iniciar(Long pedidoId, String nomeCliente, Instant criadoEm,
                                           int totalUnidades, Duration prazo) {
        return new PedidoMonitorado(pedidoId, nomeCliente, criadoEm, totalUnidades,
                criadoEm.plus(prazo), StatusMonitoramento.EM_ANDAMENTO, null, null);
    }

    /** Usado pelos adapters de persistência para reconstruir o agregado. */
    public static PedidoMonitorado reconstituir(Long pedidoId, String nomeCliente, Instant criadoEm,
                                                int totalUnidades, Instant prazoLimite,
                                                StatusMonitoramento status,
                                                Instant atrasadoEm, Instant finalizadoEm) {
        return new PedidoMonitorado(pedidoId, nomeCliente, criadoEm, totalUnidades,
                prazoLimite, status, atrasadoEm, finalizadoEm);
    }

    /** @return true se mudou de estado (ou seja, o atraso deve ser notificado uma única vez). */
    public boolean marcarComoAtrasado(Instant agora) {
        if (status != StatusMonitoramento.EM_ANDAMENTO || !agora.isAfter(prazoLimite)) {
            return false;
        }
        status = StatusMonitoramento.ATRASADO;
        atrasadoEm = agora;
        return true;
    }

    public boolean concluir(Instant quando) {
        return encerrar(StatusMonitoramento.CONCLUIDO, quando);
    }

    public boolean cancelar(Instant quando) {
        return encerrar(StatusMonitoramento.CANCELADO, quando);
    }

    private boolean encerrar(StatusMonitoramento novoStatus, Instant quando) {
        if (!status.emAberto()) {
            return false; // idempotente: evento duplicado ou fora de ordem
        }
        status = novoStatus;
        finalizadoEm = quando;
        return true;
    }

    public Long getPedidoId() { return pedidoId; }
    public String getNomeCliente() { return nomeCliente; }
    public Instant getCriadoEm() { return criadoEm; }
    public int getTotalUnidades() { return totalUnidades; }
    public Instant getPrazoLimite() { return prazoLimite; }
    public StatusMonitoramento getStatus() { return status; }
    public Instant getAtrasadoEm() { return atrasadoEm; }
    public Instant getFinalizadoEm() { return finalizadoEm; }
}
