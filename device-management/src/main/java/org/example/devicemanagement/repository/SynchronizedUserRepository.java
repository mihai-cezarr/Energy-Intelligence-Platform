package org.example.devicemanagement.repository;

import org.example.devicemanagement.entity.SynchronizedUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SynchronizedUserRepository extends JpaRepository<SynchronizedUser, UUID> {
}
