package com.goslogic.orion.maintenance.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.goslogic.orion.maintenance.domain.model.MaintenanceRequest;
import com.goslogic.orion.maintenance.domain.model.RequestStatus;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MaintenanceRequestResponse(
        @JsonProperty("id") String externalId,
        RequestStatus status,
        @JsonProperty("vehicle_id") String vehicleExternalId,
        String description,
        String severity,
        @JsonProperty("reported_at") String reportedAt,
        @JsonProperty("photo_evidence_path") String photoEvidencePath
) {

    public static MaintenanceRequestResponse from(MaintenanceRequest request) {
        return new MaintenanceRequestResponse(
                request.getExternalId(),
                request.getStatus(),
                request.getVehicleExternalId(),
                request.getDescription(),
                request.getSeverity().name(),
                request.getReportedAt().toString(),
                request.getPhotoEvidenceUrl()
        );
    }

    /** Respuesta mínima para el móvil (POST): id + status. */
    public static MaintenanceRequestResponse mobileSummary(MaintenanceRequest request) {
        return new MaintenanceRequestResponse(
                request.getExternalId(),
                request.getStatus(),
                null,
                null,
                null,
                null,
                null
        );
    }
}
