package com.pawguard.model.person;

import com.pawguard.contracts.Vaccinable;
import com.pawguard.enums.*;
import com.pawguard.model.animal.Animal;
import com.pawguard.model.transaction.MedicalRecord;
import java.time.LocalDate;
import java.util.List;

/** Dokter hewan. (Azka) */
public class Veterinarian extends Person {
    private String licenseNumber;
    private String specialization;

    public Veterinarian(int id, String fullName, String email, String phone, String username, String passwordHash,
                        String licenseNumber, String specialization) {
        super(id, fullName, email, phone, username, passwordHash);
        this.licenseNumber = licenseNumber;
        this.specialization = specialization;
    }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public void addMedicalRecord(Animal animal, MedicalRecord record) {
        animal.addMedicalRecord(record);
    }

    /** Menjadwalkan imunisasi; hanya untuk hewan yang Vaccinable. */
    public void scheduleVaccination(Animal animal, LocalDate date) {
        if (!(animal instanceof Vaccinable)) {
            throw new IllegalArgumentException(animal.getSpecies() + " tidak mendukung imunisasi");
        }
        animal.addMedicalRecord(new MedicalRecord(0, date, RecordType.VACCINATION, "Jadwal imunisasi", date, this));
    }

    @Override public Role getRole() { return Role.VET; }

    @Override public List<String> getAccessibleMenus() {
        return List.of("Data Hewan", "Rekam Medis", "Jadwal Imunisasi");
    }
}
