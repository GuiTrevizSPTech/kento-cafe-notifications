package br.com.kentocafe.notifications.application.port.out;

import br.com.kentocafe.notifications.domain.event.PedidoAtrasado;

public interface PublicadorDeAtraso {

    void publicar(PedidoAtrasado evento);
}
