package com.banco.prestamos.application.service;

import com.banco.prestamos.application.dto.LoanDecisionRequest;
import com.banco.prestamos.application.dto.LoanRequest;
import com.banco.prestamos.application.dto.LoanResponse;
import com.banco.prestamos.domain.exception.LoanAlreadyProcessedException;
import com.banco.prestamos.domain.exception.ResourceNotFoundException;
import com.banco.prestamos.domain.model.Loan;
import com.banco.prestamos.domain.model.User;
import com.banco.prestamos.domain.port.out.LoanRepositoryPort;
import com.banco.prestamos.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoanService Tests")
class LoanServiceTest {

    @Mock
    private LoanRepositoryPort loanRepositoryPort;

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private LoanService loanService;

    private User testUser;
    private User testAdmin;
    private Loan testLoan;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .fullName("Test User")
                .role(User.Role.CLIENTE)
                .build();

        testAdmin = User.builder()
                .id(2L)
                .username("admin")
                .email("admin@example.com")
                .fullName("Admin User")
                .role(User.Role.ADMINISTRADOR)
                .build();

        testLoan = Loan.builder()
                .id(1L)
                .userId(1L)
                .amount(new BigDecimal("10000.00"))
                .termMonths(12)
                .status(Loan.LoanStatus.PENDIENTE)
                .requestDate(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("Request Loan Tests")
    class RequestLoanTests {

        @Test
        @DisplayName("Should create loan successfully when valid request")
        void shouldCreateLoan_whenValidRequest() {
            // Arrange
            LoanRequest request = LoanRequest.builder()
                    .amount(new BigDecimal("10000.00"))
                    .termMonths(12)
                    .build();

            when(userRepositoryPort.findByUsername("testuser")).thenReturn(Optional.of(testUser));
            when(loanRepositoryPort.save(any(Loan.class))).thenReturn(testLoan);

            // Act
            LoanResponse response = loanService.requestLoan("testuser", request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getAmount()).isEqualByComparingTo(new BigDecimal("10000.00"));
            assertThat(response.getTermMonths()).isEqualTo(12);
            assertThat(response.getStatus()).isEqualTo("PENDIENTE");

            verify(userRepositoryPort).findByUsername("testuser");
            verify(loanRepositoryPort).save(any(Loan.class));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when user not found")
        void shouldThrowException_whenUserNotFound() {
            // Arrange
            LoanRequest request = LoanRequest.builder()
                    .amount(new BigDecimal("10000.00"))
                    .termMonths(12)
                    .build();

            when(userRepositoryPort.findByUsername("nonexistent")).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> loanService.requestLoan("nonexistent", request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Usuario no encontrado");

            verify(userRepositoryPort).findByUsername("nonexistent");
            verify(loanRepositoryPort, never()).save(any(Loan.class));
        }

        @Test
        @DisplayName("Should create loan with correct user ID")
        void shouldCreateLoanWithCorrectUserId() {
            // Arrange
            LoanRequest request = LoanRequest.builder()
                    .amount(new BigDecimal("5000.00"))
                    .termMonths(6)
                    .build();

            when(userRepositoryPort.findByUsername("testuser")).thenReturn(Optional.of(testUser));
            when(loanRepositoryPort.save(any(Loan.class))).thenAnswer(invocation -> {
                Loan savedLoan = invocation.getArgument(0);
                assertThat(savedLoan.getUserId()).isEqualTo(testUser.getId());
                assertThat(savedLoan.getStatus()).isEqualTo(Loan.LoanStatus.PENDIENTE);
                return savedLoan;
            });

            // Act
            loanService.requestLoan("testuser", request);

            // Assert
            verify(loanRepositoryPort).save(any(Loan.class));
        }
    }

    @Nested
    @DisplayName("Get My Loans Tests")
    class GetMyLoansTests {

        @Test
        @DisplayName("Should return user loans when user exists")
        void shouldReturnUserLoans_whenUserExists() {
            // Arrange
            List<Loan> loans = List.of(testLoan);
            when(userRepositoryPort.findByUsername("testuser")).thenReturn(Optional.of(testUser));
            when(loanRepositoryPort.findByUserId(1L)).thenReturn(loans);

            // Act
            List<LoanResponse> response = loanService.getMyLoans("testuser");

            // Assert
            assertThat(response).hasSize(1);
            assertThat(response.get(0).getAmount()).isEqualByComparingTo(new BigDecimal("10000.00"));

            verify(userRepositoryPort).findByUsername("testuser");
            verify(loanRepositoryPort).findByUserId(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when user not found")
        void shouldThrowException_whenUserNotFoundInGetMyLoans() {
            // Arrange
            when(userRepositoryPort.findByUsername("nonexistent")).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> loanService.getMyLoans("nonexistent"))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Usuario no encontrado");

            verify(loanRepositoryPort, never()).findByUserId(any());
        }

        @Test
        @DisplayName("Should return empty list when user has no loans")
        void shouldReturnEmptyList_whenUserHasNoLoans() {
            // Arrange
            when(userRepositoryPort.findByUsername("testuser")).thenReturn(Optional.of(testUser));
            when(loanRepositoryPort.findByUserId(1L)).thenReturn(List.of());

            // Act
            List<LoanResponse> response = loanService.getMyLoans("testuser");

            // Assert
            assertThat(response).isEmpty();
        }
    }

    @Nested
    @DisplayName("Get Pending Loans Tests")
    class GetPendingLoansTests {

        @Test
        @DisplayName("Should return all pending loans")
        void shouldReturnAllPendingLoans() {
            // Arrange
            List<Loan> pendingLoans = List.of(testLoan);
            when(loanRepositoryPort.findByStatus(Loan.LoanStatus.PENDIENTE)).thenReturn(pendingLoans);

            // Act
            List<LoanResponse> response = loanService.getPendingLoans();

            // Assert
            assertThat(response).hasSize(1);
            assertThat(response.get(0).getStatus()).isEqualTo("PENDIENTE");

            verify(loanRepositoryPort).findByStatus(Loan.LoanStatus.PENDIENTE);
        }
    }

    @Nested
    @DisplayName("Decide Loan Tests")
    class DecideLoanTests {

        @Test
        @DisplayName("Should approve loan successfully")
        void shouldApproveLoan_whenValidRequest() {
            // Arrange
            LoanDecisionRequest decision = LoanDecisionRequest.builder()
                    .approved(true)
                    .build();

            Loan approvedLoan = Loan.builder()
                    .id(1L)
                    .userId(1L)
                    .amount(new BigDecimal("10000.00"))
                    .termMonths(12)
                    .status(Loan.LoanStatus.APROBADO)
                    .requestDate(testLoan.getRequestDate())
                    .decisionDate(LocalDateTime.now())
                    .approvedBy(2L)
                    .build();

            when(userRepositoryPort.findByUsername("admin")).thenReturn(Optional.of(testAdmin));
            when(loanRepositoryPort.findById(1L)).thenReturn(Optional.of(testLoan));
            when(loanRepositoryPort.save(any(Loan.class))).thenReturn(approvedLoan);

            // Act
            LoanResponse response = loanService.decideLoan(1L, "admin", decision);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo("APROBADO");
            assertThat(response.getDecisionDate()).isNotNull();

            verify(loanRepositoryPort).findById(1L);
            verify(loanRepositoryPort).save(any(Loan.class));
        }

        @Test
        @DisplayName("Should reject loan with reason successfully")
        void shouldRejectLoan_whenValidRequestWithReason() {
            // Arrange
            LoanDecisionRequest decision = LoanDecisionRequest.builder()
                    .approved(false)
                    .rejectionReason("Ingresos insuficientes")
                    .build();

            Loan rejectedLoan = Loan.builder()
                    .id(1L)
                    .userId(1L)
                    .amount(new BigDecimal("10000.00"))
                    .termMonths(12)
                    .status(Loan.LoanStatus.RECHAZADO)
                    .rejectionReason("Ingresos insuficientes")
                    .requestDate(testLoan.getRequestDate())
                    .decisionDate(LocalDateTime.now())
                    .approvedBy(2L)
                    .build();

            when(userRepositoryPort.findByUsername("admin")).thenReturn(Optional.of(testAdmin));
            when(loanRepositoryPort.findById(1L)).thenReturn(Optional.of(testLoan));
            when(loanRepositoryPort.save(any(Loan.class))).thenReturn(rejectedLoan);

            // Act
            LoanResponse response = loanService.decideLoan(1L, "admin", decision);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo("RECHAZADO");
            assertThat(response.getRejectionReason()).isEqualTo("Ingresos insuficientes");

            verify(loanRepositoryPort).save(any(Loan.class));
        }

        @Test
        @DisplayName("Should throw LoanAlreadyProcessedException when loan already approved")
        void shouldThrowException_whenLoanAlreadyProcessed() {
            // Arrange
            testLoan.setStatus(Loan.LoanStatus.APROBADO);

            LoanDecisionRequest decision = LoanDecisionRequest.builder()
                    .approved(false)
                    .build();

            when(userRepositoryPort.findByUsername("admin")).thenReturn(Optional.of(testAdmin));
            when(loanRepositoryPort.findById(1L)).thenReturn(Optional.of(testLoan));

            // Act & Assert
            assertThatThrownBy(() -> loanService.decideLoan(1L, "admin", decision))
                    .isInstanceOf(LoanAlreadyProcessedException.class)
                    .hasMessage("El préstamo ya fue procesado");

            verify(loanRepositoryPort, never()).save(any(Loan.class));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when loan not found")
        void shouldThrowException_whenLoanNotFound() {
            // Arrange
            LoanDecisionRequest decision = LoanDecisionRequest.builder()
                    .approved(true)
                    .build();

            when(userRepositoryPort.findByUsername("admin")).thenReturn(Optional.of(testAdmin));
            when(loanRepositoryPort.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> loanService.decideLoan(999L, "admin", decision))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Préstamo no encontrado");

            verify(loanRepositoryPort, never()).save(any(Loan.class));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when admin not found")
        void shouldThrowException_whenAdminNotFound() {
            // Arrange
            LoanDecisionRequest decision = LoanDecisionRequest.builder()
                    .approved(true)
                    .build();

            when(userRepositoryPort.findByUsername("nonexistent")).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> loanService.decideLoan(1L, "nonexistent", decision))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Usuario no encontrado");

            verify(loanRepositoryPort, never()).findById(any());
            verify(loanRepositoryPort, never()).save(any(Loan.class));
        }

        @Test
        @DisplayName("Should set decision date when approving loan")
        void shouldSetDecisionDate_whenApprovingLoan() {
            // Arrange
            LoanDecisionRequest decision = LoanDecisionRequest.builder()
                    .approved(true)
                    .build();

            when(userRepositoryPort.findByUsername("admin")).thenReturn(Optional.of(testAdmin));
            when(loanRepositoryPort.findById(1L)).thenReturn(Optional.of(testLoan));
            when(loanRepositoryPort.save(any(Loan.class))).thenAnswer(invocation -> {
                Loan savedLoan = invocation.getArgument(0);
                assertThat(savedLoan.getDecisionDate()).isNotNull();
                assertThat(savedLoan.getApprovedBy()).isEqualTo(testAdmin.getId());
                return savedLoan;
            });

            // Act
            loanService.decideLoan(1L, "admin", decision);

            // Assert
            verify(loanRepositoryPort).save(any(Loan.class));
        }
    }

    @Nested
    @DisplayName("Get Loan By ID Tests")
    class GetLoanByIdTests {

        @Test
        @DisplayName("Should return loan when loan exists")
        void shouldReturnLoan_whenLoanExists() {
            // Arrange
            when(loanRepositoryPort.findById(1L)).thenReturn(Optional.of(testLoan));

            // Act
            LoanResponse response = loanService.getLoanById(1L);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(1L);
            assertThat(response.getAmount()).isEqualByComparingTo(new BigDecimal("10000.00"));

            verify(loanRepositoryPort).findById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when loan not found")
        void shouldThrowException_whenLoanNotFound() {
            // Arrange
            when(loanRepositoryPort.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> loanService.getLoanById(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("Préstamo no encontrado");
        }
    }
}

