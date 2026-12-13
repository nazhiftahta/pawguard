package com.pawguard.model.animal;

import com.pawguard.contracts.Adoptable;
import com.pawguard.enums.Gender;
import com.pawguard.model.person.Adopter;
import com.pawguard.model.person.LifestyleProfile;
import java.time.LocalDate;
import java.util.List;

/** Burung; hanya Adoptable (tidak Vaccinable). (Farrel) */
public class Bird extends Animal implements Adoptable {
    private static final double WEIGHT_RATE = 800;
    private static final double FLIGHT_FEE = 1500;

    private boolean canFly;
    private String speciesName;

    public Bird(int id, String name, int ageInMonths, Gender gender, double weightKg, LocalDate arrivalDate,
                boolean canFly, String speciesName) {
        super(id, name, ageInMonths, gender, weightKg, arrivalDate);
        this.canFly = canFly;
        this.speciesName = speciesName;
    }

    public boolean isCanFly() { return canFly; }
    public void setCanFly(boolean canFly) { this.canFly = canFly; }
    public String getSpeciesName() { return speciesName; }
    public void setSpeciesName(String speciesName) { this.speciesName = speciesName; }

    @Override public String getSpecies() { return "Bird"; }

    @Override public double calculateDailyCareCost() {
        return BASE_DAILY_FEE + getWeightKg() * WEIGHT_RATE + (canFly ? FLIGHT_FEE : 0);
    }

    @Override public List<String> getCareRequirements() {
        return List.of("Pakan biji-bijian", "Sangkar bersih", canFly ? "Ruang terbang" : "Perch aman");
    }

    @Override public boolean checkEligibility(Adopter adopter) {
        LifestyleProfile p = adopter.getProfile();
        return p != null && p.getHouseAreaM2() >= 8;
    }

    @Override public int calculateMatchScore(Adopter adopter) {
        LifestyleProfile p = adopter.getProfile();
        if (p == null) return 0;
        int housing = p.getHouseAreaM2() >= 20 ? 30 : 20;
        int experience = p.getExperienceLevel() * 5;
        int time = (int) Math.min(25, p.getFreeHoursPerDay() / 1.0 * 25);
        int safety = 20 - (p.hasOtherPets() ? 10 : 0) - (p.hasChildren() ? 3 : 0);
        return housing + experience + time + safety;
    }
}
