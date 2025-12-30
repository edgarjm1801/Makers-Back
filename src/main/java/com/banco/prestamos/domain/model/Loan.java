package com.banco.prestamos.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Loan {

    private Long id;
    private Long userId;
    private BigDecimal amount;
    private Integer termMonths;
    private LoanStatus status;
    private String rejectionReason;
    private LocalDateTime requestDate;
    private LocalDateTime decisionDate;
    private Long approvedBy;

    public enum LoanStatus {
        PENDIENTE,
        APROBADO,
        RECHAZADO
    }
}

