package org.example.monitoringmanagement.repository;

import org.example.monitoringmanagement.dto.HourlyConsumptionDTO;
import org.example.monitoringmanagement.entity.HourlyConsumption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HourlyConsumptionRepository extends JpaRepository<HourlyConsumption, UUID> {

    Optional<HourlyConsumption> findByDeviceIdAndConsumptionDateAndHourOfDay(UUID deviceId, LocalDate consumptionDate, Integer hourOfDay);
    // used for obtaining the hourly consumption for a specified device by its ID and the date and hour of a specific consumption

    @Query("""
        SELECT new org.example.monitoringmanagement.dto.HourlyConsumptionDTO(
            h.hourOfDay, SUM(h.totalKwh)
        )
        FROM HourlyConsumption h, MonitoredDevice d
        WHERE h.deviceId = d.deviceId
          AND d.assignedUserId = :userId
          AND h.consumptionDate = :date
        GROUP BY h.hourOfDay
        ORDER BY h.hourOfDay
        """)
    List<HourlyConsumptionDTO> findDailyTotalsForUser(  // method which sums the kwh for multiple devices that have
            @Param("userId") UUID userId,               // measurements at the same hours
            @Param("date") LocalDate date
    );

}
