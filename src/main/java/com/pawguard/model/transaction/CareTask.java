package com.pawguard.model.transaction;

import com.pawguard.enums.TaskStatus;
import com.pawguard.enums.TaskType;
import com.pawguard.model.animal.Animal;
import com.pawguard.model.person.Volunteer;
import java.time.LocalDate;

/** Tugas perawatan harian. (Ghazy) */
public class CareTask {
    private int id;
    private String title;
    private final TaskType type;
    private LocalDate dueDate;
    private TaskStatus status = TaskStatus.OPEN;
    private final Animal animal;
    private Volunteer assignedTo;

    public CareTask(int id, String title, TaskType type, LocalDate dueDate, Animal animal) {
        this.id = id;
        setTitle(title);
        this.type = type;
        this.dueDate = dueDate;
        this.animal = animal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Judul wajib diisi");
        this.title = title;
    }
    public TaskType getType() { return type; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public TaskStatus getStatus() { return status; }
    public Animal getAnimal() { return animal; }
    public Volunteer getAssignedTo() { return assignedTo; }

    public void assign(Volunteer v) {
        if (status != TaskStatus.OPEN) throw new IllegalStateException("Tugas sudah diambil");
        this.assignedTo = v;
        this.status = TaskStatus.ASSIGNED;
    }

    public void markCompleted() {
        if (status != TaskStatus.ASSIGNED) throw new IllegalStateException("Tugas belum diambil");
        this.status = TaskStatus.DONE;
    }

    /** Restorasi status dari repository saat objek dibangun kembali dari database. */
    public void restoreStatus(TaskStatus status) { this.status = status; }
}
