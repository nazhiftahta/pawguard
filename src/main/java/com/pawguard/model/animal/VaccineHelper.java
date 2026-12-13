package com.pawguard.model.animal;

import com.pawguard.enums.RecordType;
import com.pawguard.model.transaction.MedicalRecord;
import java.time.LocalDate;
import java.util.List;

/** Utilitas package-private: tanggal imunisasi berikutnya dari rekam medis. */
final class VaccineHelper {
    private VaccineHelper() {}

    static LocalDate nextDue(List<MedicalRecord> records, LocalDate arrival) {
        LocalDate latest = null;
        for (MedicalRecord r : records) {
            if (r.getType() == RecordType.VACCINATION && r.getNextDueDate() != null
                    && (latest == null || r.getNextDueDate().isAfter(latest))) {
                latest = r.getNextDueDate();
            }
        }
        return latest != null ? latest : arrival.plusDays(14);
    }
}
