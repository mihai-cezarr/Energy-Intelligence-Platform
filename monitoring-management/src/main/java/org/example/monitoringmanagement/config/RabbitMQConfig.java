package org.example.monitoringmanagement.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String DEVICE_SYNC_QUEUE = "sync.monitoring.devices";   // the queue for synchronization of monitoring_db with device_db
    public static final String DEVICE_DATA_QUEUE = "device-data";   // the queue through which we consume messages from the deviceSimulator
    public static final String USER_SYNC_QUEUE = "sync.monitoring.users";
    public static final String USER_DELETED = "user.deleted";
    public static final String DEVICE_LIST_QUEUE = "rpc.monitoring.devices";
    public static final String OVERCONSUMPTION_QUEUE = "alerts.overconsumption";    // the queue used for sending the overconsumption alert to the
                                                                                    // websocket microservice for a specific device
    @Bean
    public Queue deviceDataQueue() {
        return new Queue(DEVICE_DATA_QUEUE, true);
    }

    @Bean
    public Jackson2JsonMessageConverter rabbitMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);  // lets the consumer receive a Java object from a message with json format
    }

    @Bean
    public TopicExchange syncExchange() {
        return new TopicExchange("synchronization", true, false);
    }

    @Bean
    public Queue deviceSyncQueue() {
        return new Queue(DEVICE_SYNC_QUEUE, true);
    }

    @Bean
    public Binding deviceCreatedBinding() {
        return BindingBuilder.bind(deviceSyncQueue())
                .to(syncExchange())     // rabbit MQ puts device.created messages on sync.monitoring.devices
                .with("device.created");
    }

    @Bean
    public Binding deviceOwnerChangedBinding() {
        return BindingBuilder.bind(deviceSyncQueue())
                .to(syncExchange())
                .with("device.owner.changed");
    }

    @Bean
    public Queue userSyncQueue() {
        return new Queue(USER_SYNC_QUEUE, true);
    }

    @Bean
    public Binding userDeletedBinding() {
        return BindingBuilder.bind(userSyncQueue())
                .to(syncExchange())
                .with(USER_DELETED);
    }

    @Bean
    public Queue deviceListQueue() {
        return new Queue(DEVICE_LIST_QUEUE, true);
    }

    @Bean
    public Binding deviceDetailsChangedBinding() {
        return BindingBuilder.bind(deviceSyncQueue())
                .to(syncExchange())
                .with("device.details.changed");
    }

    @Bean
    public Queue overconsumptionQueue() {
        return new Queue(OVERCONSUMPTION_QUEUE, true);
    }

    @Bean
    public Queue deviceDataIngestionQueue(@Value("${monitoring.ingest-queue}") String queueName) {
        return new Queue(queueName, true);      // used to give each device-simulator an independent ingestion queue
    }
}
