package br.com.kentocafe.notifications.infrastructure.adapter.out.messaging;

import br.com.kentocafe.notifications.application.port.out.PublicadorDeAtraso;
import br.com.kentocafe.notifications.domain.event.PedidoAtrasado;
import br.com.kentocafe.notifications.infrastructure.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
class RabbitPublicadorDeAtraso implements PublicadorDeAtraso {

    private final RabbitTemplate rabbitTemplate;

    RabbitPublicadorDeAtraso(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publicar(PedidoAtrasado e) {
        PedidoAtrasadoMessage msg = new PedidoAtrasadoMessage(
                UUID.randomUUID(), "PEDIDO_ATRASADO", e.atrasadoEm(),
                e.pedidoId(), e.prazoLimite(), e.totalUnidades());
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.RK_ATRASADO, msg);
    }
}
