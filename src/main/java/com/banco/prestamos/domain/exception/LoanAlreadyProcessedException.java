package com.banco.prestamos.domain.exception;

public class LoanAlreadyProcessedException extends RuntimeException {
    public LoanAlreadyProcessedException(String message) {
        super(message);
    }
}

