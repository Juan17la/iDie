package com.clinic.exception;

import java.util.List;

import lombok.Getter;

@Getter
public class AllergyConflictException extends RuntimeException {

    private final List<String> conflictingAllergens;

    public AllergyConflictException(String message, List<String> conflictingAllergens) {
        super(message);
        this.conflictingAllergens = conflictingAllergens;
    }
}
