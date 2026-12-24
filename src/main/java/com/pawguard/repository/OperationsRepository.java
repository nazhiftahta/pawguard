package com.pawguard.repository;

import com.pawguard.enums.*;
import com.pawguard.model.person.Adopter;
import com.pawguard.model.animal.Animal;
import com.pawguard.service.AdoptionMatchingService;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** Penyimpanan alur operasional. Perubahan status terkait disimpan dalam satu transaksi. */
public final class OperationsRepository {
    private final DatabaseManager db;
    public OperationsRepository(DatabaseManager db) { this.db = db; }
    public int capacity() {
        try(Connection c=db.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT capacity FROM shelter_settings WHERE id=1")) {
            if(!r.next()) throw new IllegalStateException("Kapasitas belum diatur.");
            return r.getInt(1);
        } catch(SQLException e) { throw failure(e); }
    }

    public record TaskRow(int id, String title, String type, LocalDate dueDate, String status,
                          String animal, Integer volunteerId, int minutes) {
        public int getId(){return id;} public String getTitle(){return title;} public String getType(){return type;}
        public LocalDate getDueDate(){return dueDate;} public String getStatus(){return status;}
        public String getAnimal(){return animal;} public Integer getVolunteerId(){return volunteerId;}
        public int getMinutes(){return minutes;}
    }
    public record MedicalRow(int id, String animal, LocalDate date, String type, String description, LocalDate nextDue) {
        public int getId(){return id;} public String getAnimal(){return animal;} public LocalDate getDate(){return date;}
        public String getType(){return type;} public String getDescription(){return description;}
        public LocalDate getNextDue(){return nextDue;}
    }
    public record ApplicationRow(int id, String animal, String applicant, LocalDate date, int score,
                                 String status, String note) {
        public int getId(){return id;} public String getAnimal(){return animal;} public String getApplicant(){return applicant;}
        public LocalDate getDate(){return date;} public int getScore(){return score;}
        public String getStatus(){return status;} public String getNote(){return note;}
    }
    public List<TaskRow> tasks() {
        List<TaskRow> rows = new ArrayList<>();
        String sql="SELECT t.*, a.name animal FROM care_tasks t JOIN animals a ON a.id=t.animal_id ORDER BY t.due_date,t.id";
        try(Connection c=db.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery(sql)) {
            while(r.next()) { int v=r.getInt("volunteer_id"); Integer volunteer=r.wasNull()?null:v;
                rows.add(new TaskRow(r.getInt("id"),r.getString("title"),r.getString("type"),r.getDate("due_date").toLocalDate(),r.getString("status"),r.getString("animal"),volunteer,r.getInt("minutes_spent"))); }
        } catch(SQLException e){throw failure(e);} return rows;
    }
    public void createTask(int animal, String title, TaskType type, LocalDate due) {
        execute("INSERT INTO care_tasks(animal_id,title,type,due_date,status) VALUES(?,?,?,?,'OPEN')",animal,title,type.name(),due);
    }
    public void claimTask(int id, int user) {
        if(execute("UPDATE care_tasks SET volunteer_id=?,status='ASSIGNED' WHERE id=? AND status='OPEN'",user,id)!=1)
            throw new IllegalStateException("Tugas sudah diambil atau tidak ditemukan.");
    }
    public void completeTask(int id, int user, int minutes) {
        if(minutes<=0 || minutes>1440) throw new IllegalArgumentException("Durasi harus 1–1440 menit.");
        if(execute("UPDATE care_tasks SET status='DONE',minutes_spent=? WHERE id=? AND volunteer_id=? AND status='ASSIGNED'",minutes,id,user)!=1)
            throw new IllegalStateException("Tugas tidak dapat diselesaikan.");
    }
    public List<MedicalRow> medical() {
        List<MedicalRow> rows=new ArrayList<>();
        try(Connection c=db.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT m.*,a.name animal FROM medical_records m JOIN animals a ON a.id=m.animal_id ORDER BY m.record_date DESC,m.id DESC")) {
            while(r.next()) { java.sql.Date next=r.getDate("next_due_date"); rows.add(new MedicalRow(r.getInt("id"),r.getString("animal"),r.getDate("record_date").toLocalDate(),r.getString("type"),r.getString("description"),next==null?null:next.toLocalDate())); }
        } catch(SQLException e){throw failure(e);} return rows;
    }
    public void addMedical(int animal,int vet,LocalDate date,RecordType type,String description,LocalDate next) {
        execute("INSERT INTO medical_records(animal_id,vet_id,record_date,type,description,next_due_date) VALUES(?,?,?,?,?,?)",animal,vet,date,type.name(),description,next);
    }
    public List<ApplicationRow> applications(Integer adopter) {
        List<ApplicationRow> rows=new ArrayList<>();
        String sql="SELECT p.*,a.name animal,u.full_name applicant FROM adoption_applications p JOIN animals a ON a.id=p.animal_id JOIN users u ON u.id=p.adopter_id"+(adopter==null?"":" WHERE p.adopter_id=?")+" ORDER BY p.id DESC";
        try(Connection c=db.getConnection(); PreparedStatement s=c.prepareStatement(sql)) {
            if(adopter!=null)s.setInt(1,adopter);
            try(ResultSet r=s.executeQuery()){while(r.next()) rows.add(new ApplicationRow(r.getInt("id"),r.getString("animal"),r.getString("applicant"),r.getDate("application_date").toLocalDate(),r.getInt("match_score"),r.getString("status"),r.getString("review_note")));}
        } catch(SQLException e){throw failure(e);} return rows;
    }
    public void submit(Adopter adopter, int animalId) {
        try(Connection c=db.getConnection()) {
            c.setAutoCommit(false);
            try {
                String status;
                try(PreparedStatement p=c.prepareStatement("SELECT status FROM animals WHERE id=? FOR UPDATE")) {
                    p.setInt(1,animalId); try(ResultSet r=p.executeQuery()){if(!r.next())throw new IllegalArgumentException("Hewan tidak ditemukan."); status=r.getString(1);}
                }
                if(!"AVAILABLE".equals(status))throw new IllegalStateException("Hewan tidak tersedia.");
                Animal animal=new AnimalRepository(db).findById(animalId);
                var application=adopter.submitApplication(animal);
                try(PreparedStatement p=c.prepareStatement("INSERT INTO adoption_applications(adopter_id,animal_id,application_date,match_score,status) VALUES(?,?,?,?,'PENDING')")) {
                    p.setInt(1,adopter.getId());p.setInt(2,animalId);p.setDate(3,java.sql.Date.valueOf(application.getApplicationDate()));p.setInt(4,application.getMatchScore());p.executeUpdate();
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE animals SET status='PENDING_ADOPTION' WHERE id=?")){p.setInt(1,animalId);p.executeUpdate();}
                c.commit();
            } catch(RuntimeException|SQLException e){c.rollback();throw e;}
        } catch(SQLException e){throw failure(e);}
    }
    public void review(int id,int admin,boolean approve,String note) {
        try(Connection c=db.getConnection()) {
            c.setAutoCommit(false);
            try {
                int animal;
                try(PreparedStatement p=c.prepareStatement("SELECT animal_id FROM adoption_applications WHERE id=? AND status='PENDING' FOR UPDATE")) {
                    p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(!r.next())throw new IllegalStateException("Pengajuan sudah diproses.");animal=r.getInt(1);}
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE adoption_applications SET admin_id=?,status=?,review_note=? WHERE id=?")) {
                    p.setInt(1,admin);p.setString(2,approve?"APPROVED":"REJECTED");p.setString(3,note);p.setInt(4,id);p.executeUpdate();
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE animals SET status=? WHERE id=?")) {
                    p.setString(1,approve?"ADOPTED":"AVAILABLE");p.setInt(2,animal);p.executeUpdate();
                }
                c.commit();
            } catch(RuntimeException|SQLException e){c.rollback();throw e;}
        } catch(SQLException e){throw failure(e);}
    }
    private int execute(String sql,Object... args) {
        try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement(sql)) {
            for(int i=0;i<args.length;i++)p.setObject(i+1,args[i] instanceof LocalDate d?java.sql.Date.valueOf(d):args[i]);
            return p.executeUpdate();
        } catch(SQLException e){throw failure(e);}
    }
    private static IllegalStateException failure(SQLException e){return new IllegalStateException("Operasi database gagal.",e);}
}
