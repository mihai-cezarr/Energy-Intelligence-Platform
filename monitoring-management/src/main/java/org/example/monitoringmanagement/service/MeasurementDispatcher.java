package org.example.monitoringmanagement.service;

import org.example.monitoringmanagement.config.RabbitMQConfig;
import org.example.monitoringmanagement.dto.DeviceMeasurementDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "monitoring.dispatch.enabled", havingValue = "true")
public class MeasurementDispatcher {

    private static final Logger logger = LoggerFactory.getLogger(MeasurementDispatcher.class);

    private final RabbitTemplate rabbitTemplate;
    private final DeviceAssignmentService deviceAssignmentService;

    public MeasurementDispatcher(RabbitTemplate rabbitTemplate, DeviceAssignmentService deviceAssignmentService) {
        this.rabbitTemplate = rabbitTemplate;
        this.deviceAssignmentService = deviceAssignmentService;
    }

    @RabbitListener(queues = RabbitMQConfig.DEVICE_DATA_QUEUE, concurrency = "1")
    public void dispatchMeasurement(DeviceMeasurementDTO measurement) {
        if (measurement == null || measurement.deviceId() == null || measurement.timeStamp() == null
                || measurement.measurementValue() == null || measurement.measurementValue().signum() < 0) {
            throw new AmqpRejectAndDontRequeueException("Invalid device measurement !");
        }

        int workerId = deviceAssignmentService.provideWorkerFor(measurement.deviceId());
        String queue = "monitoring.ingest." + workerId; // construct the queue name for the current ingestion

        rabbitTemplate.convertAndSend(queue, measurement);
        logger.info("Dispatched reading for device {} to {}", measurement.deviceId(), queue);
    }

}
