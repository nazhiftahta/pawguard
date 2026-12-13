package com.pawguard.model.animal;

import com.pawguard.contracts.Adoptable;
import com.pawguard.contracts.Vaccinable;
import com.pawguard.enums.Gender;
import com.pawguard.model.person.Adopter;
import com.pawguard.model.person.LifestyleProfile;
import java.time.LocalDate;
import java.util.List;

/** Kucing. (Farrel) */
public class Cat extends Animal implements Adoptable, Vaccinable {
    private static final double WEIGHT_RATE = 1200;
    private static final double LITTER_FEE = 3000;

    private boolean isIndoorOnly;
    private boolean litterTrained;

    public Cat(int id, String name, int ageInMonths, Gender gender, double weightKg, LocalDate arrivalDate,
               boolean isIndoorOnly, boolean litterTrained) {
        super(id, name, ageInMonths, gender, weightKg, arrivalDate);
        this.isIndoorOnly = isIndoorOnly;
        this.litterTrained = litterTrained;
    }

    public boolean isIndoorOnly() { return isIndoorOnly; }
    public void setIndoorOnly(boolean v) { this.isIndoorOnly = v; }
    public boolean isLitterTrained() { return litterTrained; }
    public void setLitterTrained(boolean v) { this.litterTrained = v; }

    @Override public String getSpecies() { return "Cat"; }

    @Override public double calculateDailyCareCost() { return BASE_DAILY_FEE + getWeightKg() * WEIGHT_RATE + LITTER_FEE; }

    @Override public List<String> getCareRequirements() {
        return List.of("Makan 2x sehari", "Pasir kucing bersih", isIndoorOnly ? "Hanya di dalam rumah" : "Boleh ke luar");
    }

    @Override public boolean checkEligibility(Adopter adopter) {
        LifestyleProfile p = adopter.getProfile();
        return p != null && p.getHouseAreaM2() >= 15;
    }

    @Override public int calculateMatchScore(Adopter adopter) {
        LifestyleProfile p = adopter.getProfile();
        if (p == null) return 0;
        int housing = p.getHouseAreaM2() >= 30 ? 30 : 20;
        int experience = p.getExperienceLevel() * 5;
        int time = (int) Math.min(25, p.getFreeHoursPerDay() / 1.0 * 25);
        int safety = 20 - (p.hasOtherPets() ? 5 : 0) - (p.hasChildren() && !litterTrained ? 5 : 0);
        return housing + experience + time + safety;
    }

    @Override public List<String> getVaccineSchedule() { return List.of("Tricat", "Rabies"); }

    @Override public LocalDate getNextVaccineDate() { return VaccineHelper.nextDue(getMedicalRecords(), getArrivalDate()); }

    @Override public boolean isVaccineOverdue() { return getNextVaccineDate().isBefore(LocalDate.now()); }
}
