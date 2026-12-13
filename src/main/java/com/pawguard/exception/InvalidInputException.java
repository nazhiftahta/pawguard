package com.pawguard.exception;

/** Alias khusus untuk kesalahan input model. */
public final class InvalidInputException extends ValidationException {
    public InvalidInputException(String message) { super(message); }
}
