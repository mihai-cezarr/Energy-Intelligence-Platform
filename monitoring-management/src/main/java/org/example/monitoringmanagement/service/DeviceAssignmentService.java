package org.example.monitoringmanagement.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeviceAssignmentService {

    private final JdbcTemplate jdbcTemplate;

    public DeviceAssignmentService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int provideWorkerFor(UUID deviceId) {
        String id = deviceId.toString();

        // this keeps each device to its assigned worker
        var existing = jdbcTemplate.queryForList(
                "SELECT worker_id FROM device_worker_assignment WHERE device_id = ?",
                Integer.class,
                id
        );

        if (!existing.isEmpty()) {
            return existing.getFirst();
        }

        // ORDER BY chooses the least assigned worker
        // this query runs only for a newly created device
        int workerId = jdbcTemplate.queryForObject("""
                SELECT workers.id
                FROM (
                    SELECT 1 AS id UNION ALL SELECT 2 UNION ALL SELECT 3
                ) AS workers
                LEFT JOIN device_worker_assignment AS assignments
                    ON assignments.worker_id = workers.id
                GROUP BY workers.id
                ORDER BY COUNT(assignments.device_id), workers.id
                LIMIT 1
                """, Integer.class);

        jdbcTemplate.update(
                "INSERT INTO device_worker_assignment (device_id, worker_id) VALUES (?, ?)",
                id, workerId
        );

        return workerId;
    }

}
