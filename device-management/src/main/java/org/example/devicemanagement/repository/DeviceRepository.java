package org.example.devicemanagement.repository;


import org.example.devicemanagement.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface DeviceRepository extends JpaRepository<Device, UUID> {

    List<Device> findByUserId(UUID id);     // retrieve all the assigned devices for the given userId

    @Modifying
    @Query("UPDATE Device d SET d.userId = null WHERE d.userId = :userId")
    void unassignAllDevicesFromUser(@Param("userId") UUID userId);  // when we delete a user => we set the userId field for all
    // of the assigned devices to null so we can assign them to other
    // existent users

}
