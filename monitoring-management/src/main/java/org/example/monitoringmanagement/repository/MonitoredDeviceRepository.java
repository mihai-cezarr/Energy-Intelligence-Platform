package org.example.monitoringmanagement.repository;

import org.example.monitoringmanagement.dto.DeviceNameDTO;
import org.example.monitoringmanagement.entity.MonitoredDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MonitoredDeviceRepository extends JpaRepository<MonitoredDevice, UUID> {

    // method for setting the deleted user's assigned devices userId field to null
    @Modifying
    @Query("""                                  
            UPDATE MonitoredDevice d
            SET d.assignedUserId = NULL
            WHERE d.assignedUserId = :userId
            """)
    int removeAssignedUserId(@Param("userId") UUID userId);

    @Query("""
        SELECT new org.example.monitoringmanagement.dto.DeviceNameDTO(d.deviceId, d.name)
        FROM MonitoredDevice d
        ORDER BY d.name, d.deviceId
        """)
    List<DeviceNameDTO> findDeviceOptions();
}
