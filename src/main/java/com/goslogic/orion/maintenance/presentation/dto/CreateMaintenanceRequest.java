package com.goslogic.orion.maintenance.presentation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record CreateMaintenanceRequest(
        @NotBlank @JsonProperty("id") String id,
        @NotBlank @JsonProperty("vehicle_id") String vehicleId,
        @NotBlank String description,
        @NotBlank String severity,
        @JsonProperty("reported_at") String reportedAt,
        @JsonProperty("photo_evidence_path") String photoEvidencePath,
        Boolean synced
) {}
