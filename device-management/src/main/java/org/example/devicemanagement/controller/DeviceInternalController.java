package org.example.devicemanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.example.devicemanagement.service.DeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/internal")
public class DeviceInternalController {

    private final DeviceService deviceService;

    public DeviceInternalController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @Operation(summary = "Unassign a device from a specified user")
    @DeleteMapping("/unassign/{userId}")
    public ResponseEntity<Void> unassignAllFromUser(@PathVariable UUID userId) {
        deviceService.unassignAllFromUser(userId);
        return ResponseEntity.noContent().build();
    }

}
