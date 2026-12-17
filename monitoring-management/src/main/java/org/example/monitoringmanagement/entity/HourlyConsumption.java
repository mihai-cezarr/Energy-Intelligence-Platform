package org.example.monitoringmanagement.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "hourly_consumption")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HourlyConsumption {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", length = 16, nullable = false)
    private UUID id;

    @Column(name = "device_id", length = 16, nullable = false)
    private UUID deviceId;

    @Column(name = "consumption_date", nullable = false)
    private LocalDate consumptionDate;

    @Column(name = "hour_of_day", nullable = false)
    private Integer hourOfDay;

    @Setter
    @Column(name = "total_kwh", precision = 14, scale = 6, nullable = false)
    private BigDecimal totalKwh;

    public HourlyConsumption(UUID deviceId, LocalDate consumptionDate, Integer hourOfDay, BigDecimal totalKwh) {
        this.deviceId = deviceId;
        this.consumptionDate = consumptionDate;
        this.hourOfDay = hourOfDay;
        this.totalKwh = totalKwh;
    }

}
