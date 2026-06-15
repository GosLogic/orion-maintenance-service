package com.goslogic.orion.maintenance.presentation.rest;

import com.goslogic.orion.maintenance.application.MaintenanceRequestApplicationService;
import com.goslogic.orion.maintenance.application.MaintenanceRequestApplicationService.CreateRequestCommand;
import com.goslogic.orion.maintenance.domain.model.MaintenanceRequest;
import com.goslogic.orion.maintenance.presentation.dto.CreateMaintenanceRequest;
import com.goslogic.orion.maintenance.presentation.dto.MaintenanceRequestResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/maintenance/requests")
@Tag(name = "Maintenance Requests", description = "Solicitudes de mantenimiento correctivo reportadas por conductores")
public class MaintenanceRequestController {

    private final MaintenanceRequestApplicationService requestService;

    public MaintenanceRequestController(MaintenanceRequestApplicationService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    @Operation(summary = "Registrar solicitud de mantenimiento (idempotente por id)")
    public ResponseEntity<MaintenanceRequestResponse> createRequest(
            @Valid @RequestBody CreateMaintenanceRequest req,
            @RequestHeader("X-Tenant-Id") String tenantExternalId,
            @RequestHeader("X-Driver-Id") String driverExternalId) {
        CreateRequestCommand cmd = new CreateRequestCommand(
                req.id(),
                req.vehicleId(),
                driverExternalId,
                tenantExternalId,
                req.description(),
                req.severity(),
                req.photoEvidencePath(),
                req.reportedAt()
        );
        MaintenanceRequest request = requestService.createRequest(cmd);
        return ResponseEntity.ok(MaintenanceRequestResponse.mobileSummary(request));
    }

    @GetMapping
    @Operation(summary = "Listar solicitudes del tenant (back-office FleetManager)")
    public ResponseEntity<List<MaintenanceRequestResponse>> listByTenant(
            @RequestHeader("X-Tenant-Id") String tenantExternalId) {
        List<MaintenanceRequestResponse> responses = requestService.listByTenant(tenantExternalId)
                .stream()
                .map(MaintenanceRequestResponse::from)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{externalId}")
    @Operation(summary = "Obtener solicitud por ID externo")
    public ResponseEntity<MaintenanceRequestResponse> findByExternalId(
            @PathVariable String externalId,
            @RequestHeader("X-Tenant-Id") String tenantExternalId) {
        return ResponseEntity.ok(MaintenanceRequestResponse.from(
                requestService.findByExternalId(externalId, tenantExternalId)));
    }
}
