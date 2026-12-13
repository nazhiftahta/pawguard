package com.pawguard.exception;

public final class DataNotFoundException extends RuntimeException {
    public DataNotFoundException(String entity, int id) { super(entity + " dengan ID " + id + " tidak ditemukan"); }
}
