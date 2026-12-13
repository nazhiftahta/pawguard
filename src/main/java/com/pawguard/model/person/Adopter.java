package com.pawguard.model.person;

import com.pawguard.enums.Role;
import com.pawguard.model.animal.Animal;
import com.pawguard.model.transaction.AdoptionApplication;
import java.util.List;

/** Calon pengadopsi. (Gabriel) */
public class Adopter extends Person {
    private LifestyleProfile profile; // komposisi

    public Adopter(int id, String fullName, String email, String phone, String username, String passwordHash) {
        super(id, fullName, email, phone, username, passwordHash);
    }

    public LifestyleProfile getProfile() { return profile; }

    public void updateLifestyleProfile(LifestyleProfile profile) { this.profile = profile; }

    public AdoptionApplication submitApplication(Animal animal) {
        if (profile == null) throw new IllegalStateException("Lengkapi profil gaya hidup terlebih dahulu");
        if (!animal.isAvailableForAdoption()) throw new IllegalStateException("Hewan tidak tersedia untuk diadopsi");
        return new AdoptionApplication(0, this, animal);
    }

    @Override public Role getRole() { return Role.ADOPTER; }

    @Override public List<String> getAccessibleMenus() {
        return List.of("Katalog Hewan", "Profil Gaya Hidup", "Pengajuan Saya");
    }
}
