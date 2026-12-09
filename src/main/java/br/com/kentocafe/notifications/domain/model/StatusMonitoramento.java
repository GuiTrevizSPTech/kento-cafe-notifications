package br.com.kentocafe.notifications.domain.model;

public enum StatusMonitoramento {
    EM_ANDAMENTO,
    ATRASADO,
    CONCLUIDO,
    CANCELADO;

    /** Pedido ainda não finalizado (continua sendo acompanhado). */
    public boolean emAberto() {
        return this == EM_ANDAMENTO || this == ATRASADO;
    }
}
