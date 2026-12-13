package com.pawguard.model.person;

import com.pawguard.enums.*;
import com.pawguard.model.animal.Animal;
import com.pawguard.model.transaction.AdoptionApplication;
import com.pawguard.model.transaction.CareTask;
import java.time.LocalDate;
import java.util.List;

/** Staf pengelola shelter. (Nazhif) */
public class Admin extends Person {
    private String staffCode;

    public Admin(int id, String fullName, String email, String phone, String username, String passwordHash, String staffCode) {
        super(id, fullName, email, phone, username, passwordHash);
        this.staffCode = staffCode;
    }

    public String getStaffCode() { return staffCode; }
    public void setStaffCode(String staffCode) { this.staffCode = staffCode; }

    public void reviewApplication(AdoptionApplication app, boolean approve, String note) {
        if (approve) app.approve(this, note); else app.reject(this, note);
    }

    public CareTask createCareTask(String title, TaskType type, Animal animal, LocalDate dueDate) {
        return new CareTask(0, title, type, dueDate, animal);
    }

    @Override public Role getRole() { return Role.ADMIN; }

    @Override public List<String> getAccessibleMenus() {
        return List.of("Dashboard", "Data Hewan", "Verifikasi Adopsi", "Tugas Perawatan", "Pengguna");
    }
}
