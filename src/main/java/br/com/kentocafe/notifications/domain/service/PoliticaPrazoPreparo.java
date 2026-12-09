package br.com.kentocafe.notifications.domain.service;

import java.time.Duration;
import java.util.Objects;

/**
 * Regra de negócio: quanto tempo um pedido pode levar antes de ser considerado atrasado.
 * prazo = base + (unidades * porUnidade), limitado a um máximo.
 */
public class PoliticaPrazoPreparo {

    private final Duration base;
    private final Duration porUnidade;
    private final Duration maximo;

    public PoliticaPrazoPreparo(Duration base, Duration porUnidade, Duration maximo) {
        this.base = Objects.requireNonNull(base, "base");
        this.porUnidade = Objects.requireNonNull(porUnidade, "porUnidade");
        this.maximo = Objects.requireNonNull(maximo, "maximo");
        if (maximo.compareTo(base) < 0) {
            throw new IllegalArgumentException("maximo não pode ser menor que base");
        }
    }

    public Duration calcular(int totalUnidades) {
        int unidades = Math.max(totalUnidades, 1);
        Duration prazo = base.plus(porUnidade.multipliedBy(unidades));
        return prazo.compareTo(maximo) > 0 ? maximo : prazo;
    }
}
