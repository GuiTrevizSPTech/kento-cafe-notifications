package br.com.kentocafe.notifications.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "cafeteria.pedidos";
    public static final String EXCHANGE_DLX = "cafeteria.pedidos.dlx";
    public static final String FILA_EVENTOS = "monitor.pedidos.eventos";
    public static final String FILA_EVENTOS_DLQ = "monitor.pedidos.eventos.dlq";

    public static final String RK_CRIADO = "pedido.criado";
    public static final String RK_CONCLUIDO = "pedido.concluido";
    public static final String RK_CANCELADO = "pedido.cancelado";
    public static final String RK_ATRASADO = "pedido.atrasado";

    @Bean
    TopicExchange pedidosExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(EXCHANGE_DLX, true, false);
    }

    @Bean
    Queue filaEventos() {
        return QueueBuilder.durable(FILA_EVENTOS)
                .deadLetterExchange(EXCHANGE_DLX)
                .deadLetterRoutingKey(FILA_EVENTOS)
                .build();
    }

    @Bean
    Queue filaEventosDlq() {
        return QueueBuilder.durable(FILA_EVENTOS_DLQ).build();
    }

    @Bean
    Binding bindingDlq() {
        return BindingBuilder.bind(filaEventosDlq()).to(deadLetterExchange()).with(FILA_EVENTOS);
    }

    /** O monitor só escuta o que o backend publica; "pedido.atrasado" é dele, não volta pra cá. */
    @Bean
    Declarables bindingsEventos() {
        return new Declarables(
                BindingBuilder.bind(filaEventos()).to(pedidosExchange()).with(RK_CRIADO),
                BindingBuilder.bind(filaEventos()).to(pedidosExchange()).with(RK_CONCLUIDO),
                BindingBuilder.bind(filaEventos()).to(pedidosExchange()).with(RK_CANCELADO));
    }

    /**
     * INFERRED: o tipo vem do parâmetro do @RabbitListener, e não do header __TypeId__
     * (que traria o nome de uma classe do backend que não existe neste projeto).
     */
    @Bean
    MessageConverter messageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        typeMapper.setTrustedPackages("*");
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
