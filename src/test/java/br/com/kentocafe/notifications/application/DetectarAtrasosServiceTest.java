package br.com.kentocafe.notifications.application;

import br.com.kentocafe.notifications.application.port.out.PedidoMonitoradoRepository;
import br.com.kentocafe.notifications.application.port.out.PublicadorDeAtraso;
import br.com.kentocafe.notifications.application.usecase.DetectarAtrasosService;
import br.com.kentocafe.notifications.application.usecase.EncerrarPedidoService;
import br.com.kentocafe.notifications.application.usecase.RegistrarPedidoService;
import br.com.kentocafe.notifications.application.port.in.RegistrarPedidoUseCase.Comando;
import br.com.kentocafe.notifications.domain.event.PedidoAtrasado;
import br.com.kentocafe.notifications.domain.model.PedidoMonitorado;
import br.com.kentocafe.notifications.domain.model.StatusMonitoramento;
import br.com.kentocafe.notifications.domain.service.PoliticaPrazoPreparo;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Casos de uso testados com fakes em memória: sem Spring, sem RabbitMQ, sem banco. */
class DetectarAtrasosServiceTest {

    private static final Instant T0 = Instant.parse("2026-11-28T12:00:00Z");

    static class RepoFake implements PedidoMonitoradoRepository {
        final Map<Long, PedidoMonitorado> dados = new HashMap<>();
        public Optional<PedidoMonitorado> buscarPorId(Long id) { return Optional.ofNullable(dados.get(id)); }
        public void salvar(PedidoMonitorado p) { dados.put(p.getPedidoId(), p); }
        public List<PedidoMonitorado> buscarEmAndamentoComPrazoVencido(Instant agora) {
            return dados.values().stream()
                    .filter(p -> p.getStatus() == StatusMonitoramento.EM_ANDAMENTO
                            && p.getPrazoLimite().isBefore(agora))
                    .toList();
        }
    }

    static class PublicadorFake implements PublicadorDeAtraso {
        final List<PedidoAtrasado> publicados = new ArrayList<>();
        public void publicar(PedidoAtrasado e) { publicados.add(e); }
    }

    private final RepoFake repo = new RepoFake();
    private final PublicadorFake publicador = new PublicadorFake();
    private final PoliticaPrazoPreparo politica =
            new PoliticaPrazoPreparo(Duration.ofMinutes(3), Duration.ofMinutes(2), Duration.ofMinutes(30));
    private final RegistrarPedidoService registrar = new RegistrarPedidoService(repo, politica);
    private final EncerrarPedidoService encerrar = new EncerrarPedidoService(repo);

    private DetectarAtrasosService detectorEm(Duration depoisDeT0) {
        Clock clock = Clock.fixed(T0.plus(depoisDeT0), ZoneOffset.UTC);
        return new DetectarAtrasosService(repo, publicador, clock);
    }

    @Test
    void pedidoMaiorLevaMaisTempoParaAtrasar() {
        registrar.executar(new Comando(1L, "Ana", T0, 1));   // prazo 5 min
        registrar.executar(new Comando(2L, "Bia", T0, 6));   // prazo 15 min

        assertEquals(1, detectorEm(Duration.ofMinutes(6)).executar());
        assertEquals(1L, publicador.publicados.get(0).pedidoId());

        assertEquals(1, detectorEm(Duration.ofMinutes(16)).executar());
        assertEquals(2L, publicador.publicados.get(1).pedidoId());
    }

    @Test
    void atrasoEhNotificadoUmaUnicaVez() {
        registrar.executar(new Comando(1L, "Ana", T0, 1));
        detectorEm(Duration.ofMinutes(6)).executar();
        detectorEm(Duration.ofMinutes(7)).executar();
        assertEquals(1, publicador.publicados.size());
    }

    @Test
    void pedidoConcluidoOuCanceladoNaoAtrasa() {
        registrar.executar(new Comando(1L, "Ana", T0, 1));
        registrar.executar(new Comando(2L, "Bia", T0, 1));
        encerrar.concluir(1L, T0.plus(Duration.ofMinutes(4)));
        encerrar.cancelar(2L, T0.plus(Duration.ofMinutes(4)));

        assertEquals(0, detectorEm(Duration.ofMinutes(30)).executar());
        assertEquals(0, publicador.publicados.size());
    }

    @Test
    void eventoCriadoDuplicadoNaoReiniciaOPrazo() {
        registrar.executar(new Comando(1L, "Ana", T0, 1));
        registrar.executar(new Comando(1L, "Ana", T0.plus(Duration.ofMinutes(10)), 1));
        assertEquals(T0.plus(Duration.ofMinutes(5)), repo.dados.get(1L).getPrazoLimite());
    }

    @Test
    void encerrarPedidoDesconhecidoNaoFalha() {
        encerrar.concluir(99L, T0); // ex.: pedido criado antes do monitor existir
        assertEquals(0, repo.dados.size());
    }
}
