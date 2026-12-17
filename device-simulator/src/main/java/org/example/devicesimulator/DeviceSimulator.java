package org.example.devicesimulator;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.RpcClient;
import com.rabbitmq.client.RpcClientParams;
import org.example.devicesimulator.dto.DeviceNameDTO;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

public class DeviceSimulator {

    private static final String DEVICE_DATA_QUEUE = "device-data";
    static final ZoneId CONSUMPTION_ZONE = ZoneId.of("Europe/Bucharest");
    private static final String DEVICE_LIST_QUEUE = "rpc.monitoring.devices";
    private static final Duration MEASUREMENT_INTERVAL = Duration.ofMinutes(10);

    public static void run(
            String deviceIds,
            long intervalSeconds,
            Consumer<String> onLog
    ) throws Exception {
        publish(deviceIds, intervalSeconds, null, onLog);
    }

    public static void generateDay(
            String deviceIds,
            LocalDate date,
            Consumer<String> onLog
    ) throws Exception {
        if (!Objects.requireNonNull(date).isBefore(LocalDate.now(CONSUMPTION_ZONE))) {
            throw new IllegalArgumentException("Choose a past date for the demo.");
        }
        publish(deviceIds, 0, date, onLog);
    }

    private static void publish(
            String deviceIds,
            long intervalSeconds,
            LocalDate historyDate,
            Consumer<String> onLog
    ) throws Exception {
        var devices = Arrays.stream(deviceIds.split(",", -1))
                .map(String::trim)
                .map(UUID::fromString)
                .distinct()
                .map(id -> new SimulatedDevice(id, ThreadLocalRandom.current().nextDouble(0.15, 0.45)
                ))
                .toList();

        var factory = connectionFactory();

        var mapper = new ObjectMapper();
        var properties = new AMQP.BasicProperties.Builder()
                .contentType("application/json")
                .deliveryMode(2)
                .build();

        try (var connection = factory.newConnection("device-simulator");
             var channel = connection.createChannel()) {
            channel.queueDeclare(DEVICE_DATA_QUEUE, true, false, false, null);
            channel.confirmSelect();

            if (historyDate != null) {
                int published = publishDemoDay(channel, mapper, properties, devices, historyDate);
                onLog.accept("Published %d demo readings for %s."
                        .formatted(published, historyDate));
                return;
            }

            onLog.accept("Simulating %d device(s) every %d seconds."
                    .formatted(devices.size(), intervalSeconds));

            while (true) {
                Instant timestamp = Instant.now();

                for (var device : devices) {
                    BigDecimal kwh = publishReading(channel, mapper, properties, device, timestamp);
                    channel.waitForConfirmsOrDie(5_000);
                    onLog.accept("Published %s kWh for %s at %s."
                            .formatted(kwh, device.id(), timestamp));
                }
                Thread.sleep(Duration.ofSeconds(intervalSeconds));
            }
        }
    }

    private static int publishDemoDay(
            Channel channel,
            ObjectMapper mapper,
            AMQP.BasicProperties properties,
            List<SimulatedDevice> devices,
            LocalDate date
    ) throws IOException, InterruptedException, TimeoutException {
        Instant first = date.atStartOfDay(CONSUMPTION_ZONE).toInstant();
        Instant end = date.plusDays(1).atStartOfDay(CONSUMPTION_ZONE).toInstant();
        int published = 0;

        for (Instant timestamp = first; timestamp.isBefore(end); timestamp = timestamp.plus(MEASUREMENT_INTERVAL)) {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException();
            }
            for (var device : devices) {
                publishReading(channel, mapper, properties, device, timestamp);
                published++;
            }
        }

        channel.waitForConfirmsOrDie(15_000);
        return published;
    }

    private static BigDecimal publishReading(
            Channel channel,
            ObjectMapper mapper,
            AMQP.BasicProperties properties,
            SimulatedDevice device,
            Instant timestamp
    ) throws IOException {
        int hour = timestamp.atZone(CONSUMPTION_ZONE).getHour();
        BigDecimal kwh = generateMeasurement(device.baseLoad(), hour);
        byte[] payload = mapper.writeValueAsBytes(Map.of(
                "timestamp", timestamp.toEpochMilli(),
                "device_id", device.id().toString(),
                "measurement_value", kwh
        ));

        channel.basicPublish("", DEVICE_DATA_QUEUE, properties, payload);
        return kwh;
    }

    private static BigDecimal generateMeasurement(double baseLoad, int hour) {
        double multiplier = 1.0;

        if (hour < 6) {
            multiplier = 0.45;  // consumes less in the mornings
        } else if (hour >= 17 && hour < 23) {
            multiplier = 1.6;
        }

        double fluctuation = ThreadLocalRandom.current().nextDouble(0.9, 1.1);
        return BigDecimal.valueOf(baseLoad * multiplier * fluctuation).setScale(3, RoundingMode.HALF_UP);
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Set the environment variable :" + name);
        }
        return value;
    }

    private record SimulatedDevice(UUID id, double baseLoad) {
    }

    private static ConnectionFactory connectionFactory() {
        var environment = System.getenv();
        var factory = new ConnectionFactory();
        factory.setHost(environment.getOrDefault("RABBITMQ_HOST", "localhost"));
        factory.setPort(Integer.parseInt(
                environment.getOrDefault("RABBITMQ_PORT", "5672")
        ));
        factory.setUsername(requiredEnv("RABBITMQ_USER"));
        factory.setPassword(requiredEnv("RABBITMQ_PASS"));
        return factory;
    }

    public static List<DeviceNameDTO> listDevices() throws Exception {
        var mapper = new ObjectMapper();
        var properties = new AMQP.BasicProperties.Builder()
                .contentType("application/json")
                .build();

        try (var connection = connectionFactory().newConnection("device-simulator-picker");
             var channel = connection.createChannel()) {

            String replyQueue = channel.queueDeclare().getQueue();

            var params = new RpcClientParams()
                    .channel(channel)
                    .exchange("")
                    .routingKey(DEVICE_LIST_QUEUE)
                    .replyTo(replyQueue)
                    .timeout(5_000);

            try (var rpc = new RpcClient(params)) {
                byte[] request = mapper.writeValueAsBytes("list");
                byte[] body = rpc.doCall(properties, request).getBody();
                return mapper.readValue(body, new TypeReference<List<DeviceNameDTO>>() {});
            }
        }
    }

}
