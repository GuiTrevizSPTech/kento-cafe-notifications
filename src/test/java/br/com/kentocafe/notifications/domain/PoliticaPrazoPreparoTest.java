package br.com.kentocafe.notifications.domain;

import br.com.kentocafe.notifications.domain.service.PoliticaPrazoPreparo;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PoliticaPrazoPreparoTest {

    private final PoliticaPrazoPreparo politica =
            new PoliticaPrazoPreparo(Duration.ofMinutes(3), Duration.ofMinutes(2), Duration.ofMinutes(30));

    @Test
    void prazoCresceComQuantidadeDeUnidades() {
        assertEquals(Duration.ofMinutes(5), politica.calcular(1));
        assertEquals(Duration.ofMinutes(13), politica.calcular(5));
    }

    @Test
    void prazoNuncaPassaDoMaximo() {
        assertEquals(Duration.ofMinutes(30), politica.calcular(100));
    }

    @Test
    void zeroUnidadesTrataComoUma() {
        assertEquals(Duration.ofMinutes(5), politica.calcular(0));
    }

    @Test
    void maximoMenorQueBaseEhInvalido() {
        assertThrows(IllegalArgumentException.class, () ->
                new PoliticaPrazoPreparo(Duration.ofMinutes(10), Duration.ofMinutes(1), Duration.ofMinutes(5)));
    }
}
