package com.banco.prestamos.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para decisión de préstamo (Aprobar/Rechazar)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanDecisionRequest {

    @NotNull(message = "La decisión es obligatoria")
    private Boolean approved;

    private String rejectionReason;
}

