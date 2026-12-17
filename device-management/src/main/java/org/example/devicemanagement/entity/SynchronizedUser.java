package org.example.devicemanagement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "synchronized_user")
public class SynchronizedUser {

    @Id  // entity used for storing the consumed message from the user-management at creation
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    protected SynchronizedUser() {
    }

    public SynchronizedUser(UUID userId) {
        this.userId = userId;
    }
}
