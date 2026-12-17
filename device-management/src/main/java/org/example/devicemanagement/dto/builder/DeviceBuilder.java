package org.example.devicemanagement.dto.builder;

import org.example.devicemanagement.dto.DeviceDTO;
import org.example.devicemanagement.dto.DeviceDetailsDTO;
import org.example.devicemanagement.entity.Device;

public class DeviceBuilder {

    public static DeviceDTO toDTO(Device device) {
        return new DeviceDTO(
                device.getId(),
                device.getName(),
                device.getDescription(),
                device.getMaxConsumption(),
                device.getAddress(),
                device.getUserId()
        );
    }

    public static Device toEntity(DeviceDetailsDTO dto) {
        return Device.builder()
                .name(dto.name())
                .description(dto.description())
                .maxConsumption(dto.maxConsumption())
                .address(dto.address())
                .userId(dto.userId())
                .build();
    }

}
