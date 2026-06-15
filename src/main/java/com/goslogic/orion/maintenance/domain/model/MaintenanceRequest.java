package com.goslogic.orion.maintenance.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_requests")
@Getter
@Setter
@NoArgsConstructor
public class MaintenanceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", unique = true, nullable = false, length = 100)
    private String externalId;

    @Column(name = "vehicle_external_id", nullable = false, length = 100)
    private String vehicleExternalId;

    @Column(name = "reported_by_external_id", nullable = false, length = 100)
    private String reportedByExternalId;

    @Column(name = "tenant_external_id", nullable = false, length = 100)
    private String tenantExternalId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestStatus status = RequestStatus.PENDING;

    @Column(name = "photo_evidence_url", columnDefinition = "TEXT")
    private String photoEvidenceUrl;

    @Column(name = "reported_at", nullable = false)
    private LocalDateTime reportedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public MaintenanceRequest(String externalId,
                              String vehicleExternalId,
                              String reportedByExternalId,
                              String tenantExternalId,
                              String description,
                              Severity severity,
                              String photoEvidenceUrl,
                              LocalDateTime reportedAt) {
        this.externalId = externalId;
        this.vehicleExternalId = vehicleExternalId;
        this.reportedByExternalId = reportedByExternalId;
        this.tenantExternalId = tenantExternalId;
        this.description = description;
        this.severity = severity;
        this.photoEvidenceUrl = photoEvidenceUrl;
        this.reportedAt = reportedAt;
    }
}
