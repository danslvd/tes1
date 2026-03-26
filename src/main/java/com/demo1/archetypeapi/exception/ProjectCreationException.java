package com.demo1.archetypeapi.exception;

public class ProjectCreationException extends RuntimeException {

    public ProjectCreationException(String message) {
        super(message);
    }

    public ProjectCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
