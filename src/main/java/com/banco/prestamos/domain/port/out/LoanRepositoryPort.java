package com.banco.prestamos.domain.port.out;

import com.banco.prestamos.domain.model.Loan;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida para operaciones de persistencia de Préstamo
 */
public interface LoanRepositoryPort {

    Loan save(Loan loan);

    Optional<Loan> findById(Long id);

    List<Loan> findByUserId(Long userId);

    List<Loan> findByStatus(Loan.LoanStatus status);

    List<Loan> findAll();
}

