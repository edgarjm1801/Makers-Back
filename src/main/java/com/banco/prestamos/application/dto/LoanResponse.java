package com.banco.prestamos.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para respuesta de préstamo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanResponse {

    private Long id;
    private BigDecimal amount;
    private Integer termMonths;
    private String status;
    private String rejectionReason;
    private LocalDateTime requestDate;
    private LocalDateTime decisionDate;
}

