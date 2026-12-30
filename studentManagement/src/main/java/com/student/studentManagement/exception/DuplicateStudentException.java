package com.student.studentManagement.exception;

import lombok.Getter;

@Getter
public class DuplicateStudentException extends RuntimeException {

    private final String field;

    public DuplicateStudentException(String field, String message) {
        super(message);
        this.field = field;
    }
}
