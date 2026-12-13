package com.pawguard.model.animal;

import com.pawguard.contracts.Adoptable;
import com.pawguard.contracts.Vaccinable;
import com.pawguard.enums.*;
import com.pawguard.model.person.Adopter;
import com.pawguard.model.person.LifestyleProfile;
import com.pawguard.model.transaction.MedicalRecord;
import java.time.LocalDate;
import java.util.List;

/** Anjing. (Juandika) */
public class Dog extends Animal implements Adoptable, Vaccinable {
    private static final double WEIGHT_RATE = 1500;
    private static final double LARGE_FEE = 5000;
    private static final double WALK_FEE = 2000;

    private String breed;
    private DogSize size;
    private boolean needsDailyWalk;

    public Dog(int id, String name, int ageInMonths, Gender gender, double weightKg, LocalDate arrivalDate,
               String breed, DogSize size, boolean needsDailyWalk) {
        super(id, name, ageInMonths, gender, weightKg, arrivalDate);
        this.breed = breed;
        this.size = size;
        this.needsDailyWalk = needsDailyWalk;
    }

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public DogSize getSize() { return size; }
    public void setSize(DogSize size) { this.size = size; }
    public boolean isNeedsDailyWalk() { return needsDailyWalk; }
    public void setNeedsDailyWalk(boolean v) { this.needsDailyWalk = v; }

    @Override public String getSpecies() { return "Dog"; }

    @Override public double calculateDailyCareCost() {
        return BASE_DAILY_FEE + getWeightKg() * WEIGHT_RATE
                + (size == DogSize.LARGE ? LARGE_FEE : 0) + (needsDailyWalk ? WALK_FEE : 0);
    }

    @Override public List<String> getCareRequirements() {
        return List.of("Makan 2x sehari", needsDailyWalk ? "Jalan harian" : "Bermain di area terbuka", "Vaksin rutin");
    }

    @Override public boolean checkEligibility(Adopter adopter) {
        LifestyleProfile p = adopter.getProfile();
        if (p == null) return false;
        if (size == DogSize.LARGE && !p.hasYard() && p.getHouseAreaM2() < 50) return false;
        return p.getHousingType() != HousingType.BOARDING || size == DogSize.SMALL;
    }

    /** Hunian 30 + pengalaman 25 + waktu luang 25 + keamanan 20. */
    @Override public int calculateMatchScore(Adopter adopter) {
        LifestyleProfile p = adopter.getProfile();
        if (p == null) return 0;
        int housing;
        if (p.hasYard()) housing = 30;
        else if (p.getHouseAreaM2() >= (size == DogSize.LARGE ? 80 : 40)) housing = 20;
        else housing = size == DogSize.SMALL ? 12 : 5;
        int experience = p.getExperienceLevel() * 5;
        int time = (int) Math.min(25, p.getFreeHoursPerDay() / (needsDailyWalk ? 2.0 : 1.0) * 25);
        int safety = 20 - (p.hasChildren() && size == DogSize.LARGE ? 10 : 0) - (p.hasOtherPets() ? 5 : 0);
        return housing + experience + time + safety;
    }

    @Override public List<String> getVaccineSchedule() { return List.of("Rabies", "DHPP", "Leptospirosis"); }

    @Override public LocalDate getNextVaccineDate() { return VaccineHelper.nextDue(getMedicalRecords(), getArrivalDate()); }

    @Override public boolean isVaccineOverdue() { return getNextVaccineDate().isBefore(LocalDate.now()); }
}
