package com.pawguard.model.transaction;

import com.pawguard.contracts.Adoptable;
import com.pawguard.enums.AnimalStatus;
import com.pawguard.enums.ApplicationStatus;
import com.pawguard.model.animal.Animal;
import com.pawguard.model.person.Admin;
import com.pawguard.model.person.Adopter;
import java.time.LocalDate;

/** Kelas asosiasi Adopter-Animal. (Farrel) */
public class AdoptionApplication {
    public static final int MIN_RECOMMENDED_SCORE = 50;

    private int id;
    private final Adopter applicant;
    private final Animal animal;
    private final LocalDate applicationDate;
    private final int matchScore;
    private ApplicationStatus status = ApplicationStatus.PENDING;
    private String reviewNote;
    private Admin reviewedBy;

    public AdoptionApplication(int id, Adopter applicant, Animal animal) {
        if (!(animal instanceof Adoptable adoptable)) {
            throw new IllegalArgumentException(animal.getSpecies() + " tidak dapat diadopsi");
        }
        if (!adoptable.checkEligibility(applicant)) {
            throw new IllegalStateException("Adopter belum memenuhi syarat dasar untuk hewan ini");
        }
        this.id = id;
        this.applicant = applicant;
        this.animal = animal;
        this.applicationDate = LocalDate.now();
        this.matchScore = adoptable.calculateMatchScore(applicant);
        animal.setStatus(AnimalStatus.PENDING_ADOPTION);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Adopter getApplicant() { return applicant; }
    public Animal getAnimal() { return animal; }
    public LocalDate getApplicationDate() { return applicationDate; }
    public int getMatchScore() { return matchScore; }
    public ApplicationStatus getStatus() { return status; }
    public String getReviewNote() { return reviewNote; }
    public Admin getReviewedBy() { return reviewedBy; }
    public boolean isRecommended() { return matchScore >= MIN_RECOMMENDED_SCORE; }

    public void approve(Admin admin, String note) {
        finish(admin, note, ApplicationStatus.APPROVED, AnimalStatus.ADOPTED);
    }

    public void reject(Admin admin, String note) {
        finish(admin, note, ApplicationStatus.REJECTED, AnimalStatus.AVAILABLE);
    }

    private void finish(Admin admin, String note, ApplicationStatus s, AnimalStatus animalStatus) {
        if (status != ApplicationStatus.PENDING) throw new IllegalStateException("Pengajuan sudah diproses");
        this.reviewedBy = admin;
        this.reviewNote = note;
        this.status = s;
        animal.setStatus(animalStatus);
    }
}
