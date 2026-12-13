package com.pawguard.repository;

import com.pawguard.enums.HousingType;
import com.pawguard.exception.DataNotFoundException;
import com.pawguard.model.person.LifestyleProfile;
import java.sql.*;

/** Penyimpanan profil gaya hidup sebagai data komposisi milik adopter. */
public final class LifestyleProfileRepository {
    private final DatabaseManager db;
    public LifestyleProfileRepository(DatabaseManager db){this.db=db;}
public void save(int adopterId,LifestyleProfile p){String sql="INSERT INTO lifestyle_profiles(adopter_id,housing_type,house_area_m2,has_yard,experience_level,free_hours_per_day,has_children,has_other_pets) VALUES(?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE housing_type=VALUES(housing_type),house_area_m2=VALUES(house_area_m2),has_yard=VALUES(has_yard),experience_level=VALUES(experience_level),free_hours_per_day=VALUES(free_hours_per_day),has_children=VALUES(has_children),has_other_pets=VALUES(has_other_pets)";try(Connection c=db.getConnection();PreparedStatement s=c.prepareStatement(sql)){s.setInt(1,adopterId);s.setString(2,p.getHousingType().name());s.setInt(3,p.getHouseAreaM2());s.setBoolean(4,p.hasYard());s.setInt(5,p.getExperienceLevel());s.setDouble(6,p.getFreeHoursPerDay());s.setBoolean(7,p.hasChildren());s.setBoolean(8,p.hasOtherPets());s.executeUpdate();}catch(SQLException e){throw new IllegalStateException("Gagal menyimpan profil adopter",e);}}
    public LifestyleProfile findByAdopterId(int adopterId){String sql="SELECT * FROM lifestyle_profiles WHERE adopter_id=?";try(Connection c=db.getConnection();PreparedStatement s=c.prepareStatement(sql)){s.setInt(1,adopterId);try(ResultSet r=s.executeQuery()){if(r.next())return new LifestyleProfile(HousingType.valueOf(r.getString("housing_type")),r.getInt("house_area_m2"),r.getBoolean("has_yard"),r.getInt("experience_level"),r.getDouble("free_hours_per_day"),r.getBoolean("has_children"),r.getBoolean("has_other_pets"));}}catch(SQLException e){throw new IllegalStateException("Gagal membaca profil adopter",e);}throw new DataNotFoundException("Profil gaya hidup",adopterId);}
    public void delete(int adopterId){try(Connection c=db.getConnection();PreparedStatement s=c.prepareStatement("DELETE FROM lifestyle_profiles WHERE adopter_id=?")){s.setInt(1,adopterId);if(s.executeUpdate()==0)throw new DataNotFoundException("Profil gaya hidup",adopterId);}catch(SQLException e){throw new IllegalStateException("Gagal menghapus profil adopter",e);}}
}
