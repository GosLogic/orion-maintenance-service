package com.goslogic.orion.maintenance.domain.repository;

import com.goslogic.orion.maintenance.domain.model.MaintenanceRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {

    Optional<MaintenanceRequest> findByExternalId(String externalId);

    boolean existsByExternalId(String externalId);

    List<MaintenanceRequest> findByTenantExternalIdOrderByReportedAtDesc(String tenantExternalId);
}
