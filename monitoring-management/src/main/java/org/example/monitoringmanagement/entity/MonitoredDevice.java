package org.example.monitoringmanagement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "monitored_device")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MonitoredDevice {

    @Id
    @Column(name = "device_id", nullable = false)
    private UUID deviceId;

    @Setter
    @Column(name = "assigned_user_id")
    private UUID assignedUserId;

    @Setter
    @Column(name = "name")
    private String name;

    @Setter
    @Column(name = "max_consumption")
    private Double maxConsumption;

    public MonitoredDevice(UUID id, UUID assignedUserId) {
        this.deviceId = id;
        this.assignedUserId = assignedUserId;
    }

}
