package com.pawguard.exception;

/** Exception validasi domain yang dapat ditampilkan dengan aman ke pengguna. */
public class ValidationException extends IllegalArgumentException {
    public ValidationException(String message) { super(message); }
    public ValidationException(String message, Throwable cause) { super(message, cause); }
}
