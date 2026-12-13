package com.pawguard.contracts;

import java.time.LocalDate;
import java.util.List;

/** Kontrak imunisasi. Bird sengaja tidak mengimplementasikan. (Juandika) */
public interface Vaccinable {
    List<String> getVaccineSchedule();

    LocalDate getNextVaccineDate();

    boolean isVaccineOverdue();
}
