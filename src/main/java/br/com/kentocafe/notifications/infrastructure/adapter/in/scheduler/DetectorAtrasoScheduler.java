package br.com.kentocafe.notifications.infrastructure.adapter.in.scheduler;

import br.com.kentocafe.notifications.application.port.in.DetectarAtrasosUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DetectorAtrasoScheduler {

    private static final Logger log = LoggerFactory.getLogger(DetectorAtrasoScheduler.class);

    private final DetectarAtrasosUseCase detectarAtrasos;

    public DetectorAtrasoScheduler(DetectarAtrasosUseCase detectarAtrasos) {
        this.detectarAtrasos = detectarAtrasos;
    }

    /**
     * Se a publicação no RabbitMQ falhar, a exceção desfaz a transação e o pedido continua
     * EM_ANDAMENTO: a próxima execução tenta de novo.
     */
    @Scheduled(fixedDelayString = "${monitor.deteccao.intervalo-ms:15000}")
    @Transactional
    public void executar() {
        int marcados = detectarAtrasos.executar();
        if (marcados > 0) {
            log.info("{} pedido(s) marcado(s) como atrasado(s)", marcados);
        }
    }
}
