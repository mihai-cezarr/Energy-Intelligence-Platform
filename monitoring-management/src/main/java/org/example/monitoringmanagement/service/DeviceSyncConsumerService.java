package org.example.monitoringmanagement.service;

import org.example.monitoringmanagement.config.RabbitMQConfig;
import org.example.monitoringmanagement.dto.DeviceNameDTO;
import org.example.monitoringmanagement.dto.DeviceSyncEventDTO;
import org.example.monitoringmanagement.dto.UserDeletedEvent;
import org.example.monitoringmanagement.entity.MonitoredDevice;
import org.example.monitoringmanagement.repository.MonitoredDeviceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeviceSyncConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(DeviceSyncConsumerService.class);

    private final MonitoredDeviceRepository monitoredDeviceRepository;

    public DeviceSyncConsumerService(MonitoredDeviceRepository monitoredDeviceRepository) {
        this.monitoredDeviceRepository = monitoredDeviceRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.DEVICE_SYNC_QUEUE)
    @Transactional
    public void synchronizeDevice(DeviceSyncEventDTO deviceSyncEventDTO, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey) {
        if (deviceSyncEventDTO.deviceId() == null) {
            throw new AmqpRejectAndDontRequeueException("Missing device id !");
        }

        var existing = monitoredDeviceRepository.findById(deviceSyncEventDTO.deviceId());

        if (existing.isEmpty()) { // if it s not in monitoring_db => means we got a device.created and want to store it
            var device = new MonitoredDevice(
                    deviceSyncEventDTO.deviceId(),
                    deviceSyncEventDTO.assignedUserId()
            );
            device.setName(deviceSyncEventDTO.name());
            device.setMaxConsumption(deviceSyncEventDTO.maxConsumption());
            monitoredDeviceRepository.save(device);
            logger.info("Device registered with id {}", device.getDeviceId());
        } else if ("device.owner.changed".equals(routingKey)) {
            existing.get().setAssignedUserId(deviceSyncEventDTO.assignedUserId());
        } else if ("device.details.changed".equals(routingKey)){
            MonitoredDevice device = existing.get();

            if(deviceSyncEventDTO.name() != null){
                device.setName(deviceSyncEventDTO.name());
            }

            if(deviceSyncEventDTO.maxConsumption() != null){
                device.setMaxConsumption(deviceSyncEventDTO.maxConsumption());
            }
        }
    }

    @RabbitListener(queues = RabbitMQConfig.USER_SYNC_QUEUE)
    // we receive a message from the USER_MONITOR queue => a user was deleted => we want to delete its userId from each device from monitoring_db
    @Transactional
    public void userDeleted(UserDeletedEvent event) {
        if (event.userId() == null) {
            throw new AmqpRejectAndDontRequeueException("Missing user id !");
        }

        int removedUserId = monitoredDeviceRepository.removeAssignedUserId(event.userId());
        logger.info("Removed the assignedUserId for {} devices for user {}", removedUserId, event.userId());

    }

    @RabbitListener(queues = RabbitMQConfig.DEVICE_LIST_QUEUE)
    public List<DeviceNameDTO> listDevices(String request) {
        if (!"list".equals(request)) {
            throw new AmqpRejectAndDontRequeueException("Invalid request !");
        }

        return monitoredDeviceRepository.findDeviceOptions();
    }

}
