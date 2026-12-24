package com.pawguard.model.animal;

import com.pawguard.enums.AnimalStatus;
import com.pawguard.enums.Gender;
import com.pawguard.model.transaction.MedicalRecord;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.pawguard.exception.InvalidInputException;

/** Kelas abstrak hewan penghuni shelter. (Juandika) */
public abstract class Animal {
    /** Konstanta statis biaya dasar perawatan harian untuk seluruh spesies. */
    public static final double BASE_DAILY_FEE = 5000.0;

    private int id;
    private String name;
    private int ageInMonths;
    private Gender gender;
    private double weightKg;
    private LocalDate arrivalDate;
    private AnimalStatus status;
    private String photoPath;
    private final List<MedicalRecord> medicalRecords = new ArrayList<>(); // komposisi

    protected Animal(int id, String name, int ageInMonths, Gender gender, double weightKg, LocalDate arrivalDate) {
        this.id = id;
        setName(name);
        setAgeInMonths(ageInMonths);
        this.gender = gender;
        setWeightKg(weightKg);
        this.arrivalDate = arrivalDate;
        this.status = AnimalStatus.AVAILABLE;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new InvalidInputException("Nama hewan wajib diisi");
        this.name = name.trim();
    }

    public int getAgeInMonths() { return ageInMonths; }
    public void setAgeInMonths(int ageInMonths) {
        if (ageInMonths < 0) throw new InvalidInputException("Usia tidak boleh negatif");
        this.ageInMonths = ageInMonths;
    }

    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) {
        if (!Double.isFinite(weightKg) || weightKg <= 0) throw new InvalidInputException("Berat harus positif");
        this.weightKg = weightKg;
    }

    public LocalDate getArrivalDate() { return arrivalDate; }
    public void setArrivalDate(LocalDate arrivalDate) { this.arrivalDate = java.util.Objects.requireNonNull(arrivalDate); }

    public AnimalStatus getStatus() { return status; }
    public void setStatus(AnimalStatus status) { this.status = status; }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }

    public List<MedicalRecord> getMedicalRecords() { return Collections.unmodifiableList(medicalRecords); }

    public void addMedicalRecord(MedicalRecord record) {
        if (record == null) throw new IllegalArgumentException("Rekam medis null");
        medicalRecords.add(record);
    }

    public boolean isAvailableForAdoption() { return status == AnimalStatus.AVAILABLE; }

    public double calculateMonthlyCareCost() { return calculateDailyCareCost() * 30; }

    public abstract String getSpecies();

    public abstract double calculateDailyCareCost();

    public abstract List<String> getCareRequirements();

    @Override
    public String toString() { return getSpecies() + " " + name + " (" + ageInMonths + " bln)"; }
}
