package com.goslogic.orion.maintenance;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
/**
 * Smoke test de contexto; junto al suite de pruebas garantiza la Idempotencia
 * en la sincronizacion movil y la correcta gestion del ciclo de vida del vehiculo.
 */
class OrionMaintenanceServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
