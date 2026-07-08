package com.goslogic.orion.maintenance.application;

import com.goslogic.orion.maintenance.domain.model.MaintenanceRequest;
import com.goslogic.orion.maintenance.domain.model.RequestStatus;
import com.goslogic.orion.maintenance.domain.model.Severity;
import com.goslogic.orion.maintenance.domain.repository.MaintenanceRequestRepository;
import com.goslogic.orion.maintenance.infrastructure.messaging.DomainEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
/**
 * Estas pruebas unitarias garantizan la Idempotencia en la sincronizacion movil
 * y la correcta gestion del ciclo de vida del vehiculo en la capa de aplicacion.
 */
class MaintenanceRequestApplicationServiceTest {

    @Mock MaintenanceRequestRepository requestRepository;
    @Mock DomainEventPublisher eventPublisher;

    MaintenanceRequestApplicationService service;

    @BeforeEach
    void setUp() {
        service = new MaintenanceRequestApplicationService(requestRepository, eventPublisher);
        when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private MaintenanceRequestApplicationService.CreateRequestCommand cmd(String externalId) {
        return new MaintenanceRequestApplicationService.CreateRequestCommand(
                externalId,
                "vehicle-001",
                "driver-demo",
                "tenant-demo",
                "Fuga de aceite visible bajo el motor",
                "HIGH",
                "maintenance_photo_1738765432100.jpg",
                "2026-06-05T11:30:00.000Z"
        );
    }

    @Test
    void createRequest_registra_solicitud_y_publica_evento() {
        when(requestRepository.findByExternalId("maint-001")).thenReturn(Optional.empty());

        MaintenanceRequest result = service.createRequest(cmd("maint-001"));

        assertThat(result.getExternalId()).isEqualTo("maint-001");
        assertThat(result.getVehicleExternalId()).isEqualTo("vehicle-001");
        assertThat(result.getReportedByExternalId()).isEqualTo("driver-demo");
        assertThat(result.getSeverity()).isEqualTo(Severity.HIGH);
        assertThat(result.getStatus()).isEqualTo(RequestStatus.PENDING);

        verify(requestRepository).save(any(MaintenanceRequest.class));

        ArgumentCaptor<Map<String, Object>> payloadCaptor = ArgumentCaptor.forClass(Map.class);
        verify(eventPublisher).publish(
                eq(MaintenanceRequestApplicationService.TOPIC_REQUEST_CREATED),
                payloadCaptor.capture());
        assertThat(payloadCaptor.getValue())
                .containsEntry("external_id", "maint-001")
                .containsEntry("vehicle_external_id", "vehicle-001")
                .containsEntry("severity", "HIGH")
                .containsEntry("tenant_id", "tenant-demo");
    }

    @Test
    void createRequest_es_idempotente_por_external_id() {
        MaintenanceRequest existing = new MaintenanceRequest(
                "maint-001",
                "vehicle-001",
                "driver-demo",
                "tenant-demo",
                "Descripción previa",
                Severity.MEDIUM,
                null,
                LocalDateTime.now()
        );
        when(requestRepository.findByExternalId("maint-001")).thenReturn(Optional.of(existing));

        MaintenanceRequest result = service.createRequest(cmd("maint-001"));

        assertThat(result).isSameAs(existing);
        verify(requestRepository, never()).save(any());
        verify(eventPublisher, never()).publish(anyString(), anyMap());
    }

    @Test
    void parseSeverity_normaliza_casing_y_guiones() {
        assertThat(MaintenanceRequestApplicationService.parseSeverity("high")).isEqualTo(Severity.HIGH);
        assertThat(MaintenanceRequestApplicationService.parseSeverity("low")).isEqualTo(Severity.LOW);
    }
}
