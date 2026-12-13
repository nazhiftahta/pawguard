package com.pawguard.contracts;

import java.util.List;

/** Kontrak akses data generik. (Azka) */
public interface Repository<T> {
    void save(T item);

    T findById(int id);

    List<T> findAll();

    void update(T item);

    void delete(int id);
}
