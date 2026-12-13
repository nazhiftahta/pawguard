package com.pawguard.repository;

import com.pawguard.contracts.Repository;
import com.pawguard.exception.DataNotFoundException;
import com.pawguard.model.transaction.MedicalRecord;
import com.pawguard.enums.RecordType;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** CRUD rekam medis (PreparedStatement dan try-with-resources untuk semua operasi). */
public final class MedicalRecordRepository implements Repository<MedicalRecord> {
    private final DatabaseManager db;
    public MedicalRecordRepository(DatabaseManager db) { this.db = db; }
    // Relasi hewan disimpan terpisah oleh pemanggil; overload ini memasukkan ID hewan secara eksplisit.
    public void save(int animalId, MedicalRecord r) {
        String sql = "INSERT INTO medical_records(animal_id,vet_id,record_date,type,description,next_due_date) VALUES(?,?,?,?,?,?)";
        try (Connection c=db.getConnection(); PreparedStatement p=c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setInt(1,animalId); if(r.getVeterinarian()==null)p.setNull(2,Types.INTEGER);else p.setInt(2,r.getVeterinarian().getId()); p.setString(3,r.getRecordDate().toString());
            p.setString(4,r.getType().name()); p.setString(5,r.getDescription()); p.setString(6,r.getNextDueDate()==null?null:r.getNextDueDate().toString()); p.executeUpdate();
            try(ResultSet k=p.getGeneratedKeys()){if(k.next())r.setId(k.getInt(1));}
        } catch(SQLException e){throw new IllegalStateException("Gagal menyimpan rekam medis",e);}
    }
    @Override public void save(MedicalRecord r) { throw new IllegalArgumentException("Gunakan save(animalId, record) untuk menetapkan relasi hewan"); }
    @Override public MedicalRecord findById(int id) { return find("SELECT id,record_date,type,description,next_due_date FROM medical_records WHERE id=?",id); }
    private MedicalRecord find(String sql,int id) {
        try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement(sql)){p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(r.next())return map(r);}}
        catch(SQLException e){throw new IllegalStateException("Gagal mencari rekam medis",e);} throw new DataNotFoundException("Rekam medis",id);
    }
    @Override public List<MedicalRecord> findAll(){List<MedicalRecord> out=new ArrayList<>();try(Connection c=db.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT id,record_date,type,description,next_due_date FROM medical_records ORDER BY record_date DESC")){while(r.next())out.add(map(r));}catch(SQLException e){throw new IllegalStateException("Gagal membaca rekam medis",e);}return out;}
    public List<MedicalRecord> findByAnimalId(int animalId){List<MedicalRecord> out=new ArrayList<>();try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("SELECT id,record_date,type,description,next_due_date FROM medical_records WHERE animal_id=? ORDER BY record_date DESC")){p.setInt(1,animalId);try(ResultSet r=p.executeQuery()){while(r.next())out.add(map(r));}}catch(SQLException e){throw new IllegalStateException("Gagal membaca rekam medis",e);}return out;}
    @Override public void update(MedicalRecord r){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("UPDATE medical_records SET record_date=?,type=?,description=?,next_due_date=? WHERE id=?")){p.setString(1,r.getRecordDate().toString());p.setString(2,r.getType().name());p.setString(3,r.getDescription());p.setString(4,r.getNextDueDate()==null?null:r.getNextDueDate().toString());p.setInt(5,r.getId());if(p.executeUpdate()==0)throw new DataNotFoundException("Rekam medis",r.getId());}catch(SQLException e){throw new IllegalStateException("Gagal mengubah rekam medis",e);}}
    @Override public void delete(int id){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM medical_records WHERE id=?")){p.setInt(1,id);if(p.executeUpdate()==0)throw new DataNotFoundException("Rekam medis",id);}catch(SQLException e){throw new IllegalStateException("Gagal menghapus rekam medis",e);}}
    private MedicalRecord map(ResultSet r)throws SQLException{return new MedicalRecord(r.getInt("id"),LocalDate.parse(r.getString("record_date")),RecordType.valueOf(r.getString("type")),r.getString("description"),r.getString("next_due_date")==null?null:LocalDate.parse(r.getString("next_due_date")),null);}
}
