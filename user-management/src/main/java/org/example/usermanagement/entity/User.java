package org.example.usermanagement.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "users")
@Data   // lombok => generates getters, setters, toString, equals
@AllArgsConstructor
@NoArgsConstructor
@Builder    // dynamically construct a User instance
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)     // generare automata ID pt mysql
    private UUID id;
    private String username;
    private String email;
    private Integer age;
    private String address;

    @Enumerated(EnumType.STRING)
    private Role role;

}
