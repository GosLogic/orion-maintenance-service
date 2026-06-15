package com.goslogic.orion.maintenance.application;

import com.goslogic.orion.maintenance.application.exception.ResourceNotFoundException;
import com.goslogic.orion.maintenance.domain.model.MaintenanceRequest;
import com.goslogic.orion.maintenance.domain.model.RequestStatus;
import com.goslogic.orion.maintenance.domain.model.Severity;
import com.goslogic.orion.maintenance.domain.repository.MaintenanceRequestRepository;
import com.goslogic.orion.maintenance.infrastructure.messaging.DomainEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class MaintenanceRequestApplicationService {

    public static final String TOPIC_REQUEST_CREATED = "orion.maintenance.request-created";

    private final MaintenanceRequestRepository requestRepository;
    private final DomainEventPublisher eventPublisher;

    public MaintenanceRequestApplicationService(MaintenanceRequestRepository requestRepository,
                                                DomainEventPublisher eventPublisher) {
        this.requestRepository = requestRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Registra una solicitud de mantenimiento (POST /maintenance/requests).
     * Idempotente: si ya existe por external_id devuelve la solicitud existente sin error.
     */
    public MaintenanceRequest createRequest(CreateRequestCommand cmd) {
        Optional<MaintenanceRequest> existing = requestRepository.findByExternalId(cmd.externalId());
        if (existing.isPresent()) {
            return existing.get();
        }

        Severity severity = parseSeverity(cmd.severity());
        LocalDateTime reportedAt = parseReportedAt(cmd.reportedAt());

        MaintenanceRequest request = new MaintenanceRequest(
                cmd.externalId(),
                cmd.vehicleExternalId(),
                cmd.reportedByExternalId(),
                cmd.tenantExternalId(),
                cmd.description(),
                severity,
                cmd.photoEvidenceUrl(),
                reportedAt
        );
        requestRepository.save(request);

        eventPublisher.publish(TOPIC_REQUEST_CREATED, Map.of(
                "external_id", request.getExternalId(),
                "vehicle_external_id", request.getVehicleExternalId(),
                "severity", request.getSeverity().name(),
                "tenant_id", request.getTenantExternalId()
        ));

        return request;
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRequest> listByTenant(String tenantExternalId) {
        return requestRepository.findByTenantExternalIdOrderByReportedAtDesc(tenantExternalId);
    }

    @Transactional(readOnly = true)
    public MaintenanceRequest findByExternalId(String externalId, String tenantExternalId) {
        MaintenanceRequest request = requestRepository.findByExternalId(externalId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Solicitud de mantenimiento no encontrada: " + externalId));
        if (!request.getTenantExternalId().equals(tenantExternalId)) {
            throw new ResourceNotFoundException(
                    "Solicitud de mantenimiento no encontrada: " + externalId);
        }
        return request;
    }

    static Severity parseSeverity(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("severity es obligatorio");
        }
        String normalized = raw.trim().toUpperCase().replace("-", "_");
        return Severity.valueOf(normalized);
    }

    private static LocalDateTime parseReportedAt(String raw) {
        if (raw == null || raw.isBlank()) {
            return LocalDateTime.now();
        }
        return OffsetDateTime.parse(raw).toLocalDateTime();
    }

    public record CreateRequestCommand(
            String externalId,
            String vehicleExternalId,
            String reportedByExternalId,
            String tenantExternalId,
            String description,
            String severity,
            String photoEvidenceUrl,
            String reportedAt
    ) {}
}
