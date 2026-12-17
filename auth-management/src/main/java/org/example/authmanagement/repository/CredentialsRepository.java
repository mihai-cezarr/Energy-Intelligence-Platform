package org.example.authmanagement.repository;

import jakarta.transaction.Transactional;
import org.example.authmanagement.entity.Credentials;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CredentialsRepository extends JpaRepository<Credentials, UUID> {

    Optional<Credentials> findByUsername(String username);

    boolean existsByUsername(String username);

    @Transactional
    void deleteByUserId(UUID userId);   // used to delete the credentials for the user that ADMIN wants to delete

    Optional<Credentials> findByUserId(UUID userId);    // used to update the username and role fields from auth_db when ADMIN
    // wants to update the user with userId
}
