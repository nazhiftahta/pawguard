package com.pawguard.repository;

import com.pawguard.contracts.Repository;
import com.pawguard.enums.*;
import com.pawguard.exception.DataNotFoundException;
import com.pawguard.model.animal.Animal;
import com.pawguard.model.person.Volunteer;
import com.pawguard.model.transaction.CareTask;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** CRUD papan tugas. Id hewan dan relawan menjadi foreign key ke database. */
public final class CareTaskRepository implements Repository<CareTask> {
    private final DatabaseManager db; private final AnimalRepository animals;
    public CareTaskRepository(DatabaseManager db){this.db=db;this.animals=new AnimalRepository(db);}
    public void save(CareTask t,int animalId){String sql="INSERT INTO care_tasks(animal_id,title,type,due_date,status) VALUES(?,?,?,?,?)";try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){p.setInt(1,animalId);p.setString(2,t.getTitle());p.setString(3,t.getType().name());p.setString(4,t.getDueDate().toString());p.setString(5,t.getStatus().name());p.executeUpdate();try(ResultSet k=p.getGeneratedKeys()){if(k.next())t.setId(k.getInt(1));}}catch(SQLException e){throw new IllegalStateException("Gagal menyimpan tugas",e);}}
    @Override public void save(CareTask t){if(t.getAnimal()==null)throw new IllegalArgumentException("Tugas harus memiliki hewan");save(t,t.getAnimal().getId());}
    @Override public CareTask findById(int id){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM care_tasks WHERE id=?")){p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(r.next())return map(r);}}catch(SQLException e){throw new IllegalStateException("Gagal mencari tugas",e);}throw new DataNotFoundException("Tugas",id);}
    @Override public List<CareTask> findAll(){List<CareTask> out=new ArrayList<>();try(Connection c=db.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT * FROM care_tasks ORDER BY due_date")){while(r.next())out.add(map(r));}catch(SQLException e){throw new IllegalStateException("Gagal membaca tugas",e);}return out;}
    @Override public void update(CareTask t){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("UPDATE care_tasks SET title=?,type=?,due_date=?,status=? WHERE id=?")){p.setString(1,t.getTitle());p.setString(2,t.getType().name());p.setString(3,t.getDueDate().toString());p.setString(4,t.getStatus().name());p.setInt(5,t.getId());if(p.executeUpdate()==0)throw new DataNotFoundException("Tugas",t.getId());}catch(SQLException e){throw new IllegalStateException("Gagal mengubah tugas",e);}}
    @Override public void delete(int id){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM care_tasks WHERE id=?")){p.setInt(1,id);if(p.executeUpdate()==0)throw new DataNotFoundException("Tugas",id);}catch(SQLException e){throw new IllegalStateException("Gagal menghapus tugas",e);}}
    private CareTask map(ResultSet r)throws SQLException{Animal a=animals.findById(r.getInt("animal_id"));CareTask t=new CareTask(r.getInt("id"),r.getString("title"),TaskType.valueOf(r.getString("type")),LocalDate.parse(r.getString("due_date")),a);if(r.getString("status").equals("ASSIGNED"))t.restoreStatus(TaskStatus.ASSIGNED);if(r.getString("status").equals("DONE"))t.restoreStatus(TaskStatus.DONE);return t;}
}
