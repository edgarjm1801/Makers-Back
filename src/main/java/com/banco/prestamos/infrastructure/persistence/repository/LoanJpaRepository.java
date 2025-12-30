package com.banco.prestamos.infrastructure.persistence.repository;

import com.banco.prestamos.infrastructure.persistence.entity.LoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository JPA para Préstamo
 */
@Repository
public interface LoanJpaRepository extends JpaRepository<LoanEntity, Long> {

    List<LoanEntity> findByUserId(Long userId);

    List<LoanEntity> findByStatus(LoanEntity.LoanStatusType status);

    List<LoanEntity> findByUserIdAndStatus(Long userId, LoanEntity.LoanStatusType status);
}

