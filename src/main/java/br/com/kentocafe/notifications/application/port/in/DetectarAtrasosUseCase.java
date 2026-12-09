package br.com.kentocafe.notifications.application.port.in;

public interface DetectarAtrasosUseCase {

    /** @return quantos pedidos foram marcados como atrasados nesta execução. */
    int executar();
}
