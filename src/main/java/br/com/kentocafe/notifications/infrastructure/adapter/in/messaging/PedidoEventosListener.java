package br.com.kentocafe.notifications.infrastructure.adapter.in.messaging;

import br.com.kentocafe.notifications.application.port.in.EncerrarPedidoUseCase;
import br.com.kentocafe.notifications.application.port.in.RegistrarPedidoUseCase;
import br.com.kentocafe.notifications.infrastructure.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class PedidoEventosListener {

    private static final Logger log = LoggerFactory.getLogger(PedidoEventosListener.class);

    private final RegistrarPedidoUseCase registrar;
    private final EncerrarPedidoUseCase encerrar;

    public PedidoEventosListener(RegistrarPedidoUseCase registrar, EncerrarPedidoUseCase encerrar) {
        this.registrar = registrar;
        this.encerrar = encerrar;
    }

    @RabbitListener(queues = RabbitConfig.FILA_EVENTOS)
    @Transactional
    public void receber(PedidoEventoMessage msg) {
        log.debug("Evento recebido: {} pedido={}", msg.tipo(), msg.pedidoId());
        switch (msg.tipo()) {
            case PEDIDO_CRIADO -> registrar.executar(new RegistrarPedidoUseCase.Comando(
                    msg.pedidoId(),
                    msg.nomeCliente(),
                    msg.dtHrPedido() != null ? msg.dtHrPedido() : msg.ocorridoEm(),
                    unidades(msg)));
            case PEDIDO_CONCLUIDO -> encerrar.concluir(msg.pedidoId(), quando(msg, msg.dtHrPronto()));
            case PEDIDO_CANCELADO -> encerrar.cancelar(msg.pedidoId(), quando(msg, null));
        }
    }

    private static int unidades(PedidoEventoMessage msg) {
        if (msg.totalUnidades() != null) return msg.totalUnidades();
        return msg.quantidadeItens() != null ? msg.quantidadeItens() : 1;
    }

    private static Instant quando(PedidoEventoMessage msg, Instant preferido) {
        return preferido != null ? preferido : msg.ocorridoEm();
    }
}
