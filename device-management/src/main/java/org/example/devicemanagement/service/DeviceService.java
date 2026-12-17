package org.example.devicemanagement.service;

import org.example.devicemanagement.config.rabbitmq.RabbitMQConfig;
import org.example.devicemanagement.controller.exceptionhandlers.ResourceNotFoundException;
import org.example.devicemanagement.dto.DeviceDTO;
import org.example.devicemanagement.dto.DeviceDetailsDTO;
import org.example.devicemanagement.dto.DeviceSyncEvent;
import org.example.devicemanagement.dto.builder.DeviceBuilder;
import org.example.devicemanagement.entity.Device;
import org.example.devicemanagement.repository.DeviceRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final RabbitTemplate rabbitTemplate;

    public DeviceService(DeviceRepository deviceRepository, RabbitTemplate rabbitTemplate) {
        this.deviceRepository = deviceRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<DeviceDTO> findAll() {
        return deviceRepository.findAll().stream()
                .map(DeviceBuilder::toDTO)
                .collect(Collectors.toList());
    }

    public DeviceDTO findById(UUID id) {
        return deviceRepository.findById(id)
                .map(DeviceBuilder::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Device with id " + id + " not found !"));
    }

    // get the list with assigned devices for a specific user
    public List<DeviceDTO> findByUserId(UUID userId) {
        return deviceRepository.findByUserId(userId)
                .stream()
                .map(DeviceBuilder::toDTO)
                .collect(Collectors.toList());
    }

    private void publishDeviceEvent(String routingKey, Device device) {     // function to publish any type of event to rabbitMQ queue
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.SYNC_EXCHANGE,
                routingKey,
                new DeviceSyncEvent(device.getId(), device.getUserId(), device.getName(), device.getMaxConsumption())
        );
    }

    public UUID create(DeviceDetailsDTO deviceDetailsDTO) {
        Device device = DeviceBuilder.toEntity(deviceDetailsDTO);
        Device savedDevice = deviceRepository.save(device);

        publishDeviceEvent(RabbitMQConfig.DEVICE_CREATED, savedDevice); // publish an event when creating a device
        return savedDevice.getId();
    }

    public DeviceDTO update(UUID id, DeviceDetailsDTO deviceDetailsDTO) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device with id " + id + " not found !"));

        UUID previousOwner = device.getUserId();

        device.setName(deviceDetailsDTO.name());
        device.setDescription(deviceDetailsDTO.description());
        device.setMaxConsumption(deviceDetailsDTO.maxConsumption());
        device.setAddress(deviceDetailsDTO.address());
        if (deviceDetailsDTO.userId() != null) {
            device.setUserId(deviceDetailsDTO.userId());
        }

        Device savedDevice = deviceRepository.save(device);
        publishDeviceEvent(RabbitMQConfig.DEVICE_DETAILS_CHANGED, savedDevice);
        if (!Objects.equals(previousOwner, savedDevice.getUserId())) {
            publishDeviceEvent(RabbitMQConfig.DEVICE_OWNER_CHANGED, savedDevice);   // publish an OwnerChanged event when editing the device userId
        }
        return DeviceBuilder.toDTO(savedDevice);
    }

    public void delete(UUID id) {
        if (!deviceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Device with id " + id + " not found !");
        }
        deviceRepository.deleteById(id);
    }

    // assign a device to a specific user as ADMIN
    public DeviceDTO assignToUser(UUID deviceId, UUID userId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device with id " + deviceId + " not found !"));
        device.setUserId(userId);

        Device savedDevice = deviceRepository.save(device);
        publishDeviceEvent(RabbitMQConfig.DEVICE_OWNER_CHANGED, savedDevice);   // publish event when assigning the device to a user
        return DeviceBuilder.toDTO(savedDevice);
    }

    // unassign a device from its current user
    public DeviceDTO unassignFromUser(UUID deviceId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device with id " + deviceId + " not found !"));

        device.setUserId(null);
        Device savedDevice = deviceRepository.save(device);
        publishDeviceEvent(RabbitMQConfig.DEVICE_OWNER_CHANGED, savedDevice);   // publish an event to set the userId to null in the monitoring_db
        return DeviceBuilder.toDTO(savedDevice);
    }

    @Transactional  // all the operations are successfully made or none of them
    // used when deleting a user to unassign each device from him/her
    public void unassignAllFromUser(UUID userId) {
        deviceRepository.unassignAllDevicesFromUser(userId);
    }

}
