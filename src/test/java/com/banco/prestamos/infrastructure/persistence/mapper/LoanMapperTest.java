package com.banco.prestamos.infrastructure.persistence.mapper;
}
    }
        }
            assertThat(resultDomain.getApprovedBy()).isEqualTo(originalDomain.getApprovedBy());
            assertThat(resultDomain.getDecisionDate()).isEqualTo(originalDomain.getDecisionDate());
            assertThat(resultDomain.getRequestDate()).isEqualTo(originalDomain.getRequestDate());
            assertThat(resultDomain.getRejectionReason()).isEqualTo(originalDomain.getRejectionReason());
            assertThat(resultDomain.getStatus()).isEqualTo(originalDomain.getStatus());
            assertThat(resultDomain.getTermMonths()).isEqualTo(originalDomain.getTermMonths());
            assertThat(resultDomain.getAmount()).isEqualByComparingTo(originalDomain.getAmount());
            assertThat(resultDomain.getUserId()).isEqualTo(originalDomain.getUserId());
            assertThat(resultDomain.getId()).isEqualTo(originalDomain.getId());
            assertThat(resultDomain).isNotNull();
            // Assert

            Loan resultDomain = loanMapper.toDomain(entity);
            LoanEntity entity = loanMapper.toEntity(originalDomain);
            // Act

                    .build();
                    .approvedBy(50L)
                    .decisionDate(LocalDateTime.of(2025, 12, 30, 15, 0))
                    .requestDate(LocalDateTime.of(2025, 12, 30, 10, 0))
                    .rejectionReason("Test reason")
                    .status(Loan.LoanStatus.PENDIENTE)
                    .termMonths(24)
                    .amount(new BigDecimal("15000.50"))
                    .userId(100L)
                    .id(1L)
            Loan originalDomain = Loan.builder()
            // Arrange
        void shouldMaintainDataIntegrity_whenRoundTripConversion() {
        @DisplayName("Should maintain data integrity in round-trip conversion")
        @Test

    class BidirectionalMappingTests {
    @DisplayName("Bidirectional Mapping Tests")
    @Nested

    }
        }
            assertThat(entity).isNull();
            // Assert

            LoanEntity entity = loanMapper.toEntity(domain);
            // Act

            Loan domain = null;
            // Arrange
        void shouldReturnNull_whenDomainIsNull() {
        @DisplayName("Should return null when domain is null")
        @Test

        }
            assertThat(entity.getRejectionReason()).isEqualTo("Historial crediticio negativo");
            assertThat(entity.getStatus()).isEqualTo(LoanEntity.LoanStatusType.RECHAZADO);
            assertThat(entity).isNotNull();
            // Assert

            LoanEntity entity = loanMapper.toEntity(domain);
            // Act

                    .build();
                    .approvedBy(51L)
                    .decisionDate(LocalDateTime.now())
                    .requestDate(LocalDateTime.now())
                    .rejectionReason("Historial crediticio negativo")
                    .status(Loan.LoanStatus.RECHAZADO)
                    .termMonths(60)
                    .amount(new BigDecimal("50000.00"))
                    .userId(300L)
                    .id(3L)
            Loan domain = Loan.builder()
            // Arrange
        void shouldMapRejectedLoan_whenDomainIsRejected() {
        @DisplayName("Should map rejected loan domain correctly")
        @Test

        }
            assertThat(entity.getApprovedBy()).isEqualTo(50L);
            assertThat(entity.getDecisionDate()).isEqualTo(decisionDate);
            assertThat(entity.getStatus()).isEqualTo(LoanEntity.LoanStatusType.APROBADO);
            assertThat(entity).isNotNull();
            // Assert

            LoanEntity entity = loanMapper.toEntity(domain);
            // Act

                    .build();
                    .approvedBy(50L)
                    .decisionDate(decisionDate)
                    .requestDate(requestDate)
                    .status(Loan.LoanStatus.APROBADO)
                    .termMonths(36)
                    .amount(new BigDecimal("25000.00"))
                    .userId(200L)
                    .id(2L)
            Loan domain = Loan.builder()

            LocalDateTime decisionDate = LocalDateTime.now();
            LocalDateTime requestDate = LocalDateTime.now().minusDays(1);
            // Arrange
        void shouldMapApprovedLoan_whenDomainIsApproved() {
        @DisplayName("Should map approved loan domain correctly")
        @Test

        }
            assertThat(entity.getApprovedBy()).isNull();
            assertThat(entity.getDecisionDate()).isNull();
            assertThat(entity.getRequestDate()).isEqualTo(LocalDateTime.of(2025, 12, 30, 10, 0));
            assertThat(entity.getRejectionReason()).isNull();
            assertThat(entity.getStatus()).isEqualTo(LoanEntity.LoanStatusType.PENDIENTE);
            assertThat(entity.getTermMonths()).isEqualTo(24);
            assertThat(entity.getAmount()).isEqualByComparingTo(new BigDecimal("15000.50"));
            assertThat(entity.getUserId()).isEqualTo(100L);
            assertThat(entity.getId()).isEqualTo(1L);
            assertThat(entity).isNotNull();
            // Assert

            LoanEntity entity = loanMapper.toEntity(domain);
            // Act

                    .build();
                    .approvedBy(null)
                    .decisionDate(null)
                    .requestDate(LocalDateTime.of(2025, 12, 30, 10, 0))
                    .rejectionReason(null)
                    .status(Loan.LoanStatus.PENDIENTE)
                    .termMonths(24)
                    .amount(new BigDecimal("15000.50"))
                    .userId(100L)
                    .id(1L)
            Loan domain = Loan.builder()
            // Arrange
        void shouldMapDomainToEntity_whenValidDomain() {
        @DisplayName("Should map domain to entity correctly")
        @Test

    class ToEntityTests {
    @DisplayName("toEntity Tests")
    @Nested

    }
        }
            assertThat(domain).isNull();
            // Assert

            Loan domain = loanMapper.toDomain(entity);
            // Act

            LoanEntity entity = null;
            // Arrange
        void shouldReturnNull_whenEntityIsNull() {
        @DisplayName("Should return null when entity is null")
        @Test

        }
            assertThat(domain.getRejectionReason()).isEqualTo("Ingresos insuficientes");
            assertThat(domain.getStatus()).isEqualTo(Loan.LoanStatus.RECHAZADO);
            assertThat(domain).isNotNull();
            // Assert

            Loan domain = loanMapper.toDomain(entity);
            // Act

                    .build();
                    .approvedBy(51L)
                    .decisionDate(LocalDateTime.now())
                    .requestDate(LocalDateTime.now())
                    .rejectionReason("Ingresos insuficientes")
                    .status(LoanEntity.LoanStatusType.RECHAZADO)
                    .termMonths(60)
                    .amount(new BigDecimal("50000.00"))
                    .userId(300L)
                    .id(3L)
            LoanEntity entity = LoanEntity.builder()
            // Arrange
        void shouldMapRejectedLoan_whenEntityIsRejected() {
        @DisplayName("Should map rejected loan entity correctly")
        @Test

        }
            assertThat(domain.getApprovedBy()).isEqualTo(50L);
            assertThat(domain.getDecisionDate()).isEqualTo(decisionDate);
            assertThat(domain.getStatus()).isEqualTo(Loan.LoanStatus.APROBADO);
            assertThat(domain).isNotNull();
            // Assert

            Loan domain = loanMapper.toDomain(entity);
            // Act

                    .build();
                    .approvedBy(50L)
                    .decisionDate(decisionDate)
                    .requestDate(requestDate)
                    .status(LoanEntity.LoanStatusType.APROBADO)
                    .termMonths(36)
                    .amount(new BigDecimal("25000.00"))
                    .userId(200L)
                    .id(2L)
            LoanEntity entity = LoanEntity.builder()

            LocalDateTime decisionDate = LocalDateTime.now();
            LocalDateTime requestDate = LocalDateTime.now().minusDays(1);
            // Arrange
        void shouldMapApprovedLoan_whenEntityIsApproved() {
        @DisplayName("Should map approved loan entity correctly")
        @Test

        }
            assertThat(domain.getApprovedBy()).isNull();
            assertThat(domain.getDecisionDate()).isNull();
            assertThat(domain.getRequestDate()).isEqualTo(LocalDateTime.of(2025, 12, 30, 10, 0));
            assertThat(domain.getRejectionReason()).isNull();
            assertThat(domain.getStatus()).isEqualTo(Loan.LoanStatus.PENDIENTE);
            assertThat(domain.getTermMonths()).isEqualTo(24);
            assertThat(domain.getAmount()).isEqualByComparingTo(new BigDecimal("15000.50"));
            assertThat(domain.getUserId()).isEqualTo(100L);
            assertThat(domain.getId()).isEqualTo(1L);
            assertThat(domain).isNotNull();
            // Assert

            Loan domain = loanMapper.toDomain(entity);
            // Act

                    .build();
                    .approvedBy(null)
                    .decisionDate(null)
                    .requestDate(LocalDateTime.of(2025, 12, 30, 10, 0))
                    .rejectionReason(null)
                    .status(LoanEntity.LoanStatusType.PENDIENTE)
                    .termMonths(24)
                    .amount(new BigDecimal("15000.50"))
                    .userId(100L)
                    .id(1L)
            LoanEntity entity = LoanEntity.builder()
            // Arrange
        void shouldMapEntityToDomain_whenValidEntity() {
        @DisplayName("Should map entity to domain correctly")
        @Test

    class ToDomainTests {
    @DisplayName("toDomain Tests")
    @Nested

    }
        loanMapper = new LoanMapper();
    void setUp() {
    @BeforeEach

    private LoanMapper loanMapper;

class LoanMapperTest {
@DisplayName("LoanMapper Tests")

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import com.banco.prestamos.infrastructure.persistence.entity.LoanEntity;
import com.banco.prestamos.domain.model.Loan;


