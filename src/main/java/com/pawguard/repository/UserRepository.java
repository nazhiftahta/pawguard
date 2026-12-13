package com.pawguard.repository;

import com.pawguard.contracts.Repository;
import com.pawguard.enums.Role;
import com.pawguard.exception.DataNotFoundException;
import com.pawguard.model.person.*;
import java.sql.*;
import java.util.*;

/** Persistensi dasar pengguna beserta subtipe Person. */
public final class UserRepository implements Repository<Person> {
    private final DatabaseManager db;
    public UserRepository(DatabaseManager db){this.db=db;}
    @Override public void save(Person u){String sql="INSERT INTO users(role,full_name,email,phone,username,password_hash,extra1,extra2) VALUES(?,?,?,?,?,?,?,?)";try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){bind(p,u);p.executeUpdate();try(ResultSet k=p.getGeneratedKeys()){if(k.next())u.setId(k.getInt(1));}}catch(SQLException e){throw new IllegalStateException("Gagal menyimpan pengguna",e);}}
    private void bind(PreparedStatement p,Person u)throws SQLException{p.setString(1,u.getRole().name());p.setString(2,u.getFullName());p.setString(3,u.getEmail());p.setString(4,u.getPhone());p.setString(5,u.getUsername());p.setString(6,u.getPasswordHash());p.setString(7,u instanceof Admin a?a.getStaffCode():u instanceof Veterinarian v?v.getLicenseNumber():u instanceof Volunteer v?v.getAvailability():null);p.setString(8,u instanceof Veterinarian v?v.getSpecialization():null);}
    @Override public Person findById(int id){return one("SELECT * FROM users WHERE id=?",id);}
    public Person findByUsername(String username){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM users WHERE username=?")){p.setString(1,username);try(ResultSet r=p.executeQuery()){if(r.next())return map(r);}}catch(SQLException e){throw new IllegalStateException("Gagal mencari pengguna",e);}return null;}
    private Person one(String sql,int id){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement(sql)){p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(r.next())return map(r);}}catch(SQLException e){throw new IllegalStateException("Gagal membaca pengguna",e);}throw new DataNotFoundException("Pengguna",id);}
    @Override public List<Person> findAll(){List<Person> out=new ArrayList<>();try(Connection c=db.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT * FROM users ORDER BY full_name")){while(r.next())out.add(map(r));}catch(SQLException e){throw new IllegalStateException("Gagal membaca pengguna",e);}return out;}
    private Person map(ResultSet r)throws SQLException{int id=r.getInt("id");String n=r.getString("full_name"),e=r.getString("email"),ph=r.getString("phone"),u=r.getString("username"),h=r.getString("password_hash");return switch(Role.valueOf(r.getString("role"))){case ADMIN->new Admin(id,n,e,ph,u,h,r.getString("extra1"));case VET->new Veterinarian(id,n,e,ph,u,h,r.getString("extra1"),r.getString("extra2"));case VOLUNTEER->new Volunteer(id,n,e,ph,u,h,r.getString("extra1"));case ADOPTER->new Adopter(id,n,e,ph,u,h);};}
    @Override public void update(Person u){String sql="UPDATE users SET role=?,full_name=?,email=?,phone=?,username=?,password_hash=?,extra1=?,extra2=? WHERE id=?";try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement(sql)){bind(p,u);p.setInt(9,u.getId());if(p.executeUpdate()==0)throw new DataNotFoundException("Pengguna",u.getId());}catch(SQLException e){throw new IllegalStateException("Gagal mengubah pengguna",e);}}
    @Override public void delete(int id){try(Connection c=db.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM users WHERE id=?")){p.setInt(1,id);if(p.executeUpdate()==0)throw new DataNotFoundException("Pengguna",id);}catch(SQLException e){throw new IllegalStateException("Gagal menghapus pengguna",e);}}
}
