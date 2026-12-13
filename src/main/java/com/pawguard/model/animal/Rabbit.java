package com.pawguard.model.animal;

import com.pawguard.contracts.Adoptable;
import com.pawguard.contracts.Vaccinable;
import com.pawguard.enums.Gender;
import com.pawguard.model.person.Adopter;
import com.pawguard.model.person.LifestyleProfile;
import java.time.LocalDate;
import java.util.List;

/** Kelinci. (Ghazy) */
public class Rabbit extends Animal implements Adoptable, Vaccinable {
    private static final double WEIGHT_RATE = 1000;
    private static final double HAY_FEE = 2500;
    private static final double BIG_CAGE_FEE = 1500;

    private int cageSizeCm;
    private boolean isNeutered;

    public Rabbit(int id, String name, int ageInMonths, Gender gender, double weightKg, LocalDate arrivalDate,
                  int cageSizeCm, boolean isNeutered) {
        super(id, name, ageInMonths, gender, weightKg, arrivalDate);
        this.cageSizeCm = cageSizeCm;
        this.isNeutered = isNeutered;
    }

    public int getCageSizeCm() { return cageSizeCm; }
    public void setCageSizeCm(int cageSizeCm) { this.cageSizeCm = cageSizeCm; }
    public boolean isNeutered() { return isNeutered; }
    public void setNeutered(boolean v) { this.isNeutered = v; }

    @Override public String getSpecies() { return "Rabbit"; }

    @Override public double calculateDailyCareCost() {
        return BASE_DAILY_FEE + getWeightKg() * WEIGHT_RATE + HAY_FEE + (cageSizeCm >= 100 ? BIG_CAGE_FEE : 0);
    }

    @Override public List<String> getCareRequirements() {
        return List.of("Rumput kering (hay) setiap hari", "Kandang min. 100 cm", "Ruang gerak harian");
    }

    @Override public boolean checkEligibility(Adopter adopter) {
        LifestyleProfile p = adopter.getProfile();
        return p != null && p.getHouseAreaM2() >= 10;
    }

    @Override public int calculateMatchScore(Adopter adopter) {
        LifestyleProfile p = adopter.getProfile();
        if (p == null) return 0;
        int housing = p.hasYard() ? 30 : (p.getHouseAreaM2() >= 25 ? 24 : 15);
        int experience = p.getExperienceLevel() * 5;
        int time = (int) Math.min(25, p.getFreeHoursPerDay() / 1.5 * 25);
        int safety = 20 - (p.hasChildren() ? 5 : 0) - (p.hasOtherPets() ? 5 : 0);
        return housing + experience + time + safety;
    }

    @Override public List<String> getVaccineSchedule() { return List.of("RHDV", "Myxomatosis"); }

    @Override public LocalDate getNextVaccineDate() { return VaccineHelper.nextDue(getMedicalRecords(), getArrivalDate()); }

    @Override public boolean isVaccineOverdue() { return getNextVaccineDate().isBefore(LocalDate.now()); }
}
