package com.pawguard.model.person;

import com.pawguard.enums.HousingType;

/** Profil gaya hidup; komposisi dari Adopter. (Gabriel) */
public class LifestyleProfile {
    private HousingType housingType;
    private int houseAreaM2;
    private boolean hasYard;
    private int experienceLevel; // 1-5
    private double freeHoursPerDay;
    private boolean hasChildren;
    private boolean hasOtherPets;

    public LifestyleProfile(HousingType housingType, int houseAreaM2, boolean hasYard, int experienceLevel,
                            double freeHoursPerDay, boolean hasChildren, boolean hasOtherPets) {
        setHousingType(housingType);
        setHouseAreaM2(houseAreaM2);
        this.hasYard = hasYard;
        setExperienceLevel(experienceLevel);
        setFreeHoursPerDay(freeHoursPerDay);
        this.hasChildren = hasChildren;
        this.hasOtherPets = hasOtherPets;
    }

    public HousingType getHousingType() { return housingType; }
    public void setHousingType(HousingType h) {
        if (h == null) throw new IllegalArgumentException("Tipe hunian wajib");
        this.housingType = h;
    }
    public int getHouseAreaM2() { return houseAreaM2; }
    public void setHouseAreaM2(int a) {
        if (a <= 0) throw new IllegalArgumentException("Luas harus positif");
        this.houseAreaM2 = a;
    }
    public boolean hasYard() { return hasYard; }
    public boolean isYard() { return hasYard; }
    public void setHasYard(boolean v) { this.hasYard = v; }
    public int getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(int l) {
        if (l < 1 || l > 5) throw new IllegalArgumentException("Pengalaman 1-5");
        this.experienceLevel = l;
    }
    public double getFreeHoursPerDay() { return freeHoursPerDay; }
    public void setFreeHoursPerDay(double h) {
        if (h < 0 || h > 24) throw new IllegalArgumentException("Jam bebas 0-24");
        this.freeHoursPerDay = h;
    }
    public boolean hasChildren() { return hasChildren; }
    public boolean isChildren() { return hasChildren; }
    public void setHasChildren(boolean v) { this.hasChildren = v; }
    public boolean hasOtherPets() { return hasOtherPets; }
    public boolean isOtherPets() { return hasOtherPets; }
    public void setHasOtherPets(boolean v) { this.hasOtherPets = v; }
}
