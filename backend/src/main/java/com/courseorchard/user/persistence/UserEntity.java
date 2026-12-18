package com.courseorchard.user.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** One row of the table users. A JPA class of its own: the domain User has no annotations. */
@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)        // AUTO_INCREMENT
    Long id;

    @Column(name = "full_name", nullable = false, length = 80)
    String fullName;

    @Column(nullable = false, length = 120, unique = true)
    String email;

    @Column(nullable = false, length = 20)
    String role;

    @Column(name = "created_at")
    Instant createdAt;

    @Column(name = "password_hash", length = 100)       // V5__security.sql (Chapter 10)
    String passwordHash;

    protected UserEntity() {
        // JPA needs a constructor without parameters
    }
}
