package com.pawguard.model.person;

import com.pawguard.enums.Role;
import com.pawguard.model.transaction.CareTask;
import java.util.List;

/** Relawan perawatan. (Ghazy) */
public class Volunteer extends Person {
    private String availability;
    private int totalHoursContributed;

    public Volunteer(int id, String fullName, String email, String phone, String username, String passwordHash,
                     String availability) {
        super(id, fullName, email, phone, username, passwordHash);
        this.availability = availability;
    }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
    public int getTotalHoursContributed() { return totalHoursContributed; }

    /** @return true bila tugas OPEN dan berhasil diambil */
    public boolean claimTask(CareTask task) {
        if (task.getStatus() != com.pawguard.enums.TaskStatus.OPEN) return false;
        task.assign(this);
        return true;
    }

    public void completeTask(CareTask task, int hours) {
        if (task.getAssignedTo() != this) throw new IllegalStateException("Tugas bukan milik relawan ini");
        if (hours <= 0) throw new IllegalArgumentException("Jam harus positif");
        task.markCompleted();
        totalHoursContributed += hours;
    }

    @Override public Role getRole() { return Role.VOLUNTEER; }

    @Override public List<String> getAccessibleMenus() {
        return List.of("Tugas Tersedia", "Tugas Saya", "Riwayat Kontribusi");
    }
}
