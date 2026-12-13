package com.pawguard.service;

import com.pawguard.contracts.Adoptable;
import com.pawguard.model.animal.Animal;
import com.pawguard.model.person.Adopter;
import java.util.Comparator;
import java.util.List;

/** Memeringkat kandidat adopsi dengan aturan skor dari kontrak Adoptable. */
public final class AdoptionMatchingService {
    public static final int MINIMUM_SCORE = 50;
    private AdoptionMatchingService() { }
    public static int score(Animal animal, Adopter adopter) {
        if (!(animal instanceof Adoptable a) || adopter == null) return 0;
        return Math.max(0, Math.min(100, a.calculateMatchScore(adopter)));
    }
    public static List<Animal> rank(List<Animal> animals, Adopter adopter) {
        return animals.stream().filter(a -> a.isAvailableForAdoption() && a instanceof Adoptable)
                .filter(a -> ((Adoptable)a).checkEligibility(adopter))
                .sorted(Comparator.comparingInt((Animal a) -> score(a, adopter)).reversed()).toList();
    }
}
