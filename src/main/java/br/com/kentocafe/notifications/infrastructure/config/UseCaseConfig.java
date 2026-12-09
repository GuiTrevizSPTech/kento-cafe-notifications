package br.com.kentocafe.notifications.infrastructure.config;

import br.com.kentocafe.notifications.application.port.in.DetectarAtrasosUseCase;
import br.com.kentocafe.notifications.application.port.in.EncerrarPedidoUseCase;
import br.com.kentocafe.notifications.application.port.in.RegistrarPedidoUseCase;
import br.com.kentocafe.notifications.application.port.out.PedidoMonitoradoRepository;
import br.com.kentocafe.notifications.application.port.out.PublicadorDeAtraso;
import br.com.kentocafe.notifications.application.usecase.DetectarAtrasosService;
import br.com.kentocafe.notifications.application.usecase.EncerrarPedidoService;
import br.com.kentocafe.notifications.application.usecase.RegistrarPedidoService;
import br.com.kentocafe.notifications.domain.service.PoliticaPrazoPreparo;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Único lugar onde o Spring "conhece" domínio e casos de uso: as camadas internas ficam sem anotações. */
@Configuration
public class UseCaseConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    PoliticaPrazoPreparo politicaPrazoPreparo(PrazoProperties p) {
        return new PoliticaPrazoPreparo(p.base(), p.porUnidade(), p.maximo());
    }

    @Bean
    RegistrarPedidoUseCase registrarPedidoUseCase(PedidoMonitoradoRepository repo, PoliticaPrazoPreparo politica) {
        return new RegistrarPedidoService(repo, politica);
    }

    @Bean
    EncerrarPedidoUseCase encerrarPedidoUseCase(PedidoMonitoradoRepository repo) {
        return new EncerrarPedidoService(repo);
    }

    @Bean
    DetectarAtrasosUseCase detectarAtrasosUseCase(PedidoMonitoradoRepository repo,
                                                  PublicadorDeAtraso publicador, Clock clock) {
        return new DetectarAtrasosService(repo, publicador, clock);
    }
}
