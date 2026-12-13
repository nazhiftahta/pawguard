package com.pawguard.model.transaction;

import com.pawguard.enums.RecordType;
import com.pawguard.model.person.Veterinarian;
import java.time.LocalDate;

/** Rekam medis hewan. (Azka) */
public class MedicalRecord {
    private int id;
    private final LocalDate recordDate;
    private final RecordType type;
    private String description;
    private LocalDate nextDueDate;
    private final Veterinarian veterinarian;

    public MedicalRecord(int id, LocalDate recordDate, RecordType type, String description,
                         LocalDate nextDueDate, Veterinarian veterinarian) {
        this.id = id;
        this.recordDate = recordDate;
        this.type = type;
        this.description = description;
        this.nextDueDate = nextDueDate;
        this.veterinarian = veterinarian;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDate getRecordDate() { return recordDate; }
    public RecordType getType() { return type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getNextDueDate() { return nextDueDate; }
    public void setNextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; }
    public Veterinarian getVeterinarian() { return veterinarian; }
}
