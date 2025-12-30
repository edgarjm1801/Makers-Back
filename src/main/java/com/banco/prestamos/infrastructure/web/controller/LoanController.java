package com.banco.prestamos.infrastructure.web.controller;

import com.banco.prestamos.application.dto.LoanDecisionRequest;
import com.banco.prestamos.application.dto.LoanRequest;
import com.banco.prestamos.application.dto.LoanResponse;
import com.banco.prestamos.application.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<LoanResponse> requestLoan(
            @Valid @RequestBody LoanRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(loanService.requestLoan(authentication.getName(), request));
    }

    @GetMapping("/my-loans")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<List<LoanResponse>> getMyLoans(Authentication authentication) {
        return ResponseEntity.ok(loanService.getMyLoans(authentication.getName()));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<LoanResponse>> getAllLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @GetMapping("/admin/pending")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<List<LoanResponse>> getPendingLoans() {
        return ResponseEntity.ok(loanService.getPendingLoans());
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<LoanResponse> getLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @PutMapping("/admin/{id}/decision")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<LoanResponse> decideLoan(
            @PathVariable Long id,
            @Valid @RequestBody LoanDecisionRequest decision,
            Authentication authentication
    ) {
        return ResponseEntity.ok(loanService.decideLoan(id, authentication.getName(), decision));
    }
}

