package br.com.kentocafe.notifications.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/** monitor.prazo.* no application.yml (formato ISO-8601: PT3M = 3 minutos). */
@ConfigurationProperties(prefix = "monitor.prazo")
public record PrazoProperties(Duration base, Duration porUnidade, Duration maximo) {
    public PrazoProperties {
        if (base == null) base = Duration.ofMinutes(3);
        if (porUnidade == null) porUnidade = Duration.ofMinutes(2);
        if (maximo == null) maximo = Duration.ofMinutes(30);
    }
}
