package org.example.devicemanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.devicemanagement.dto.DeviceDTO;
import org.example.devicemanagement.dto.DeviceDetailsDTO;
import org.example.devicemanagement.service.DeviceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/api/devices")
@Tag(name = "Device Controller", description = "Endpoints for managing devices and user-device associations")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @Operation(summary = "Get all devices")
    @GetMapping
    public ResponseEntity<List<DeviceDTO>> getAllDevices() {
        return ResponseEntity.ok(deviceService.findAll());
    }

    @Operation(summary = "Get device by ID")
    @GetMapping("/{id}")
    public ResponseEntity<DeviceDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(deviceService.findById(id));
    }

    @Operation(summary = "Get devices assigned to a specific user (ADMIN or the user who wants to view their assigned devices)")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DeviceDTO>> getByUserId(@PathVariable UUID userId, Authentication authentication) throws AccessDeniedException {
        boolean isAdmin = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN"));
        if (!isAdmin && !userId.toString().equals(authentication.getDetails())) {
            throw new AccessDeniedException("You can only view your own devices !");
        }
        // else if the authenticated user has ADMIN role or is the one that wants to see its owned devices => let him
        return ResponseEntity.ok(deviceService.findByUserId(userId));
    }

    @Operation(summary = "Create device")
    @PostMapping
    public ResponseEntity<UUID> create(@RequestBody @Valid DeviceDetailsDTO deviceDetailsDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deviceService.create(deviceDetailsDTO));
    }

    @Operation(summary = "Update device details")
    @PutMapping("/{id}")
    public ResponseEntity<DeviceDTO> update(@PathVariable UUID id, @RequestBody @Valid DeviceDetailsDTO deviceDetailsDTO) {
        return ResponseEntity.ok(deviceService.update(id, deviceDetailsDTO));
    }

    @Operation(summary = "Assign a device to a user (ADMIN)")
    @PutMapping("/{deviceId}/assign/{userId}")
    public ResponseEntity<DeviceDTO> assignToUser(@PathVariable UUID deviceId, @PathVariable UUID userId) {
        return ResponseEntity.ok(deviceService.assignToUser(deviceId, userId));
    }

    @Operation(summary = "Unassign a device")
    @PutMapping("/{deviceId}/unassign")
    public ResponseEntity<DeviceDTO> unassign(@PathVariable UUID deviceId) {
        return ResponseEntity.ok(deviceService.unassignFromUser(deviceId));
    }

    @Operation(summary = "Delete device")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deviceService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
