package com.pawguard;

import static org.junit.jupiter.api.Assertions.*;

import com.pawguard.enums.*;
import com.pawguard.exception.ShelterFullException;
import com.pawguard.model.animal.*;
import com.pawguard.model.person.*;
import com.pawguard.model.shelter.Shelter;
import com.pawguard.model.transaction.*;
import com.pawguard.service.PasswordHasher;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class OopCoreTest {
    private static final LocalDate D = LocalDate.of(2026, 1, 1);

    private Adopter adopter() {
        Adopter a = new Adopter(1, "Budi", "b@x.com", "0812", "budi", PasswordHasher.hash("Password123!"));
        a.updateLifestyleProfile(new LifestyleProfile(HousingType.HOUSE, 80, true, 4, 3, false, false));
        return a;
    }

    @Test void costFormulasMatchProposal() {
        assertEquals(11000, new Rabbit(1, "R", 6, Gender.FEMALE, 2, D, 120, true).calculateDailyCareCost(), 0.01);
        assertEquals(6740, new Bird(2, "B", 6, Gender.MALE, 0.3, D, true, "Lovebird").calculateDailyCareCost(), 0.01);
        assertEquals(12800, new Cat(3, "C", 6, Gender.MALE, 4, D, true, true).calculateDailyCareCost(), 0.01);
        assertEquals(42000, new Dog(4, "D", 12, Gender.MALE, 20, D, "Mix", DogSize.LARGE, true).calculateDailyCareCost(), 0.01);
    }

    @Test void polymorphismAndInterfaces() {
        Animal bird = new Bird(2, "B", 6, Gender.MALE, 0.3, D, true, "Lovebird");
        assertFalse(bird instanceof com.pawguard.contracts.Vaccinable);
        assertTrue(bird instanceof com.pawguard.contracts.Adoptable);
    }

    @Test void encapsulationValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Cat(1, " ", 1, Gender.MALE, 3, D, true, true));
        assertThrows(IllegalArgumentException.class, () -> new LifestyleProfile(HousingType.HOUSE, 10, true, 9, 2, false, false));
    }

    @Test void adoptionFlow() {
        Dog dog = new Dog(1, "Rex", 12, Gender.MALE, 10, D, "Mix", DogSize.MEDIUM, true);
        Adopter ad = adopter();
        AdoptionApplication app = ad.submitApplication(dog);
        assertEquals(AnimalStatus.PENDING_ADOPTION, dog.getStatus());
        assertTrue(app.getMatchScore() >= 0 && app.getMatchScore() <= 100);
        Admin admin = new Admin(9, "Adm", "a@x.com", "1", "adm", "h", "S1");
        admin.reviewApplication(app, true, "ok");
        assertEquals(AnimalStatus.ADOPTED, dog.getStatus());
        assertThrows(IllegalStateException.class, () -> app.reject(admin, "x"));
    }

    @Test void volunteerTaskFlow() {
        Cat cat = new Cat(1, "Mimi", 6, Gender.FEMALE, 3, D, true, true);
        Admin admin = new Admin(9, "Adm", "a@x.com", "1", "adm", "h", "S1");
        Volunteer v = new Volunteer(2, "Vol", "v@x.com", "1", "vol", "h", "weekend");
        CareTask t = admin.createCareTask("Beri makan", TaskType.FEEDING, cat, D);
        assertTrue(v.claimTask(t));
        assertFalse(new Volunteer(3, "V2", "v2@x.com", "1", "v2", "h", "-").claimTask(t));
        v.completeTask(t, 2);
        assertEquals(TaskStatus.DONE, t.getStatus());
        assertEquals(2, v.getTotalHoursContributed());
    }

    @Test void vaccinationOnlyForVaccinable() {
        Veterinarian vet = new Veterinarian(5, "Drh", "d@x.com", "1", "vet", "h", "L1", "Umum");
        Bird bird = new Bird(2, "B", 6, Gender.MALE, 0.3, D, true, "Lovebird");
        assertThrows(IllegalArgumentException.class, () -> vet.scheduleVaccination(bird, D));
        Dog dog = new Dog(1, "Rex", 12, Gender.MALE, 10, D, "Mix", DogSize.SMALL, false);
        vet.scheduleVaccination(dog, D.plusDays(30));
        assertEquals(D.plusDays(30), dog.getNextVaccineDate());
    }

    @Test void shelterCapacity() {
        Shelter s = new Shelter("S", "Bandung", 1);
        assertTrue(s.addAnimal(new Cat(1, "A", 1, Gender.MALE, 3, D, true, true)));
        assertThrows(ShelterFullException.class,
                () -> s.addAnimal(new Cat(2, "B", 1, Gender.MALE, 3, D, true, true)));
        assertEquals(100.0, s.getOccupancyRate(), 0.01);
    }

    @Test void loginMenusPerRole() {
        Person p = new Admin(1, "Adm", "a@x.com", "1", "adm", PasswordHasher.hash("SecretPass123"), "S1");
        assertTrue(p.verifyPassword("SecretPass123"));
        assertFalse(p.verifyPassword("salah"));
        assertEquals(Role.ADMIN, p.getRole());
    }
}
