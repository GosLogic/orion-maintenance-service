package com.goslogic.orion.maintenance.infrastructure.config;

import com.goslogic.orion.maintenance.domain.model.MaintenanceRequest;
import com.goslogic.orion.maintenance.domain.model.Severity;
import com.goslogic.orion.maintenance.domain.repository.MaintenanceRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Datos demo alineados con el contrato móvil (03-id-and-enum-mapping.md).
 */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final MaintenanceRequestRepository requestRepository;

    public DataSeeder(MaintenanceRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (requestRepository.existsByExternalId("maint-demo-001")) {
            log.info("[DataSeeder] Datos demo ya existentes — omitiendo seed");
            return;
        }

        MaintenanceRequest demo = new MaintenanceRequest(
                "maint-demo-001",
                "vehicle-001",
                "driver-demo",
                "tenant-demo",
                "Fuga de aceite visible bajo el motor (demo)",
                Severity.HIGH,
                "maintenance_photo_demo.jpg",
                LocalDateTime.of(2026, 6, 5, 11, 30)
        );
        requestRepository.save(demo);

        log.info("[DataSeeder] Solicitud demo creada: maint-demo-001 (vehicle-001, tenant-demo)");
    }
}
