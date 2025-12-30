package com.banco.prestamos.infrastructure.persistence.adapter;

import com.banco.prestamos.domain.model.Loan;
import com.banco.prestamos.domain.port.out.LoanRepositoryPort;
import com.banco.prestamos.infrastructure.persistence.entity.LoanEntity;
import com.banco.prestamos.infrastructure.persistence.mapper.LoanMapper;
import com.banco.prestamos.infrastructure.persistence.repository.LoanJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Adaptador de persistencia para Préstamo
 * Implementa el puerto de salida usando JPA
 */
@Component
@RequiredArgsConstructor
public class LoanPersistenceAdapter implements LoanRepositoryPort {

    private final LoanJpaRepository loanJpaRepository;
    private final LoanMapper loanMapper;

    @Override
    public Loan save(Loan loan) {
        var entity = loanMapper.toEntity(loan);
        var savedEntity = loanJpaRepository.save(entity);
        return loanMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Loan> findById(Long id) {
        return loanJpaRepository.findById(id)
                .map(loanMapper::toDomain);
    }

    @Override
    public List<Loan> findByUserId(Long userId) {
        return loanJpaRepository.findByUserId(userId)
                .stream()
                .map(loanMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Loan> findByStatus(Loan.LoanStatus status) {
        var entityStatus = LoanEntity.LoanStatusType.valueOf(status.name());
        return loanJpaRepository.findByStatus(entityStatus)
                .stream()
                .map(loanMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Loan> findAll() {
        return loanJpaRepository.findAll()
                .stream()
                .map(loanMapper::toDomain)
                .collect(Collectors.toList());
    }
}

