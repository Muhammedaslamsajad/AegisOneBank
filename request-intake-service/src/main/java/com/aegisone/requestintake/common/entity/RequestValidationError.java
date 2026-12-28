package com.aegisone.requestintake.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "request_validation_errors",
        indexes = {
                @Index(name = "idx_validation_errors_request_id", columnList = "request_id")
        }
)
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestValidationError {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "request_id", nullable = false, updatable = false, length = 64)
    private String requestId;

    @Column(name = "validation_code", nullable = false, updatable = false, length = 64)
    private String validationCode;

    @Column(name = "validation_message", nullable = false, updatable = false, length = 500)
    private String validationMessage;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
