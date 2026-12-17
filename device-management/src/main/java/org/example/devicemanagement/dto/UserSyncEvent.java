package org.example.devicemanagement.dto;

import java.util.UUID;

public record UserSyncEvent(
        UUID userId     // used for storing in the synchronized_user table in device_db
) {
}
