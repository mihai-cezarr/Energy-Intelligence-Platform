package org.example.monitoringmanagement.service;

import lombok.RequiredArgsConstructor;
import org.example.monitoringmanagement.config.RabbitMQConfig;
import org.example.monitoringmanagement.dto.DeviceMeasurementDTO;
import org.example.monitoringmanagement.dto.OverConsumptionAlert;
import org.example.monitoringmanagement.entity.HourlyConsumption;
import org.example.monitoringmanagement.repository.HourlyConsumptionRepository;
import org.example.monitoringmanagement.repository.MonitoredDeviceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class MeasurementConsumerService {

    private static final ZoneId CONSUMPTION_ZONE = ZoneId.of("Europe/Bucharest");
    private final RabbitTemplate rabbitTemplate;
    private static final Logger log = LoggerFactory.getLogger(MeasurementConsumerService.class);
    private final MonitoredDeviceRepository monitoredDeviceRepository;
    private final HourlyConsumptionRepository hourlyConsumptionRepository;

    @RabbitListener(queues = "${monitoring.ingest-queue}", concurrency = "1")
    @Transactional
    public void consume(DeviceMeasurementDTO measurement) {     // consume the measurement from the device simulator
        if (measurement.timeStamp() == null ||
                measurement.deviceId() == null ||
                measurement.measurementValue() == null ||
                measurement.measurementValue().signum() < 0) {
            throw new AmqpRejectAndDontRequeueException("Invalid device measurement !");
        }

        var deviceId = measurement.deviceId();
        var device = monitoredDeviceRepository.findById(deviceId)
                .orElseThrow(() -> new AmqpRejectAndDontRequeueException("Unkown device id: " + deviceId));

        var measuredAt = Instant.ofEpochMilli(measurement.timeStamp()).atZone(CONSUMPTION_ZONE);
        var date = measuredAt.toLocalDate();
        int hour = measuredAt.getHour();
        var value = measurement.measurementValue().setScale(6, RoundingMode.HALF_UP);

        var existing = hourlyConsumptionRepository.findByDeviceIdAndConsumptionDateAndHourOfDay(deviceId, date, hour);

        BigDecimal previousTotal = existing     // obtain the previous total readings in KWH
                .map(HourlyConsumption::getTotalKwh)
                .orElse(BigDecimal.ZERO);
        BigDecimal updatedTotal = previousTotal.add(value);     // add the current reading value to the updated total kwh

        if (existing.isPresent()) {
            existing.get().setTotalKwh(updatedTotal);
        } else { // else we save it
            hourlyConsumptionRepository.save(new HourlyConsumption(deviceId, date, hour, updatedTotal));
        }

        Double maxConsumption = device.getMaxConsumption();
        if (maxConsumption != null && device.getAssignedUserId() != null) {
            BigDecimal limit = BigDecimal.valueOf(maxConsumption);

            if (previousTotal.compareTo(limit) <= 0 && updatedTotal.compareTo(limit) > 0) {
                // if the current measurement for the device exceeds its maxConsumption => we alert its owner
                publishAfterCommit(new OverConsumptionAlert(deviceId, device.getName(), device.getAssignedUserId(), date, hour, updatedTotal, limit));
            }
        }

        log.info("Received {} kwh from device {} at {}", value, deviceId, measuredAt);  // display the received measurements from the queue
    }

    private void publishAfterCommit(OverConsumptionAlert alert) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        try {
                            rabbitTemplate.convertAndSend(
                                    RabbitMQConfig.OVERCONSUMPTION_QUEUE, alert     // send the alert to the overconsumption queue to notify the
                            );                                                      // websocket service about the device that exceeded its maxConsumption
                        } catch (AmqpException ex) {
                            log.error("Failed to publish alert for device {}", alert.deviceId(), ex);
                        }
                    }
                }
        );
    }

}
