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
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepositoryPort loanRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;

    @Transactional
    @CacheEvict(value = "loans", allEntries = true)
    public LoanResponse requestLoan(String username, LoanRequest request) {
        User user = findUserByUsername(username);
        Loan loan = createLoan(user.getId(), request);
        Loan savedLoan = loanRepositoryPort.save(loan);
        return mapToResponse(savedLoan);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "loans", key = "#username")
    public List<LoanResponse> getMyLoans(String username) {
        User user = findUserByUsername(username);
        return loanRepositoryPort.findByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "loans", key = "'all'")
    public List<LoanResponse> getAllLoans() {
        return loanRepositoryPort.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "loans", key = "'pending'")
    public List<LoanResponse> getPendingLoans() {
        return loanRepositoryPort.findByStatus(Loan.LoanStatus.PENDIENTE)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "loans", key = "#id")
    public LoanResponse getLoanById(Long id) {
        Loan loan = findLoanById(id);
        return mapToResponse(loan);
    }

    @Transactional
    @CacheEvict(value = "loans", allEntries = true)
    public LoanResponse decideLoan(Long loanId, String adminUsername, LoanDecisionRequest decision) {
        User admin = findUserByUsername(adminUsername);
        Loan loan = findLoanById(loanId);
        validateLoanIsPending(loan);
        updateLoanStatus(loan, admin.getId(), decision);
        Loan updatedLoan = loanRepositoryPort.save(loan);
        return mapToResponse(updatedLoan);
    }

    private User findUserByUsername(String username) {
        return userRepositoryPort.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private Loan findLoanById(Long id) {
        return loanRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo no encontrado"));
    }

    private Loan createLoan(Long userId, LoanRequest request) {
        return Loan.builder()
                .userId(userId)
                .amount(request.getAmount())
                .termMonths(request.getTermMonths())
                .status(Loan.LoanStatus.PENDIENTE)
                .requestDate(LocalDateTime.now())
                .build();
    }

    private void validateLoanIsPending(Loan loan) {
        if (loan.getStatus() != Loan.LoanStatus.PENDIENTE) {
            throw new LoanAlreadyProcessedException("El préstamo ya fue procesado");
        }
    }

    private void updateLoanStatus(Loan loan, Long adminId, LoanDecisionRequest decision) {
        loan.setStatus(decision.getApproved() ? Loan.LoanStatus.APROBADO : Loan.LoanStatus.RECHAZADO);
        loan.setDecisionDate(LocalDateTime.now());
        loan.setApprovedBy(adminId);

        if (!decision.getApproved() && decision.getRejectionReason() != null) {
            loan.setRejectionReason(decision.getRejectionReason());
        }
    }

    private LoanResponse mapToResponse(Loan loan) {
        return LoanResponse.builder()
                .id(loan.getId())
                .amount(loan.getAmount())
                .termMonths(loan.getTermMonths())
                .status(loan.getStatus().name())
                .rejectionReason(loan.getRejectionReason())
                .requestDate(loan.getRequestDate())
                .decisionDate(loan.getDecisionDate())
                .build();
    }
}

