package com.banco.prestamos.infrastructure.persistence.mapper;

import com.banco.prestamos.domain.model.Loan;
import com.banco.prestamos.infrastructure.persistence.entity.LoanEntity;
import org.springframework.stereotype.Component;

@Component
public class LoanMapper {

    public Loan toDomain(LoanEntity entity) {
        if (entity == null) {
            return null;
        }

        return Loan.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .amount(entity.getAmount())
                .termMonths(entity.getTermMonths())
                .status(Loan.LoanStatus.valueOf(entity.getStatus().name()))
                .rejectionReason(entity.getRejectionReason())
                .requestDate(entity.getRequestDate())
                .decisionDate(entity.getDecisionDate())
                .approvedBy(entity.getApprovedBy())
                .build();
    }

    public LoanEntity toEntity(Loan domain) {
        if (domain == null) {
            return null;
        }

        return LoanEntity.builder()
                .id(domain.getId())
                .userId(domain.getUserId())
                .amount(domain.getAmount())
                .termMonths(domain.getTermMonths())
                .status(LoanEntity.LoanStatusType.valueOf(domain.getStatus().name()))
                .rejectionReason(domain.getRejectionReason())
                .requestDate(domain.getRequestDate())
                .decisionDate(domain.getDecisionDate())
                .approvedBy(domain.getApprovedBy())
                .build();
    }
}

