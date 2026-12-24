package com.pawguard.repository;

import com.pawguard.contracts.Repository;
import com.pawguard.enums.*;
import com.pawguard.model.animal.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.pawguard.exception.DataNotFoundException;

/** Repository MySQL untuk Animal (polimorfik via kolom species); query memakai PreparedStatement. (Azka) */
public class AnimalRepository implements Repository<Animal> {
    private final DatabaseManager db;

    public AnimalRepository(DatabaseManager db) { this.db = db; }

    @Override
    public void save(Animal a) {
        String sql = "INSERT INTO animals(species,name,age_in_months,gender,weight_kg,arrival_date,status,photo_path,"
                + "breed,dog_size,needs_daily_walk,indoor_only,litter_trained,cage_size_cm,neutered,can_fly,species_name)"
                + " VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
            try (Statement lock = c.createStatement(); ResultSet capacity = lock.executeQuery("SELECT capacity FROM shelter_settings WHERE id=1 FOR UPDATE")) {
                if (!capacity.next()) throw new IllegalStateException("Kapasitas shelter belum diatur.");
                int maximum = capacity.getInt(1);
                try (Statement count = c.createStatement(); ResultSet occupied = count.executeQuery("SELECT COUNT(*) FROM animals WHERE status<>'ADOPTED'")) {
                    occupied.next();
                    if (occupied.getInt(1) >= maximum) throw new com.pawguard.exception.ShelterFullException("Shelter penuh (" + maximum + ").");
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, a);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) a.setId(k.getInt(1)); }
            }
            c.commit();
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        } catch (SQLException e) { throw new IllegalStateException(e); }
    }

    @Override
    public Animal findById(int id) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM animals WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); throw new DataNotFoundException("Hewan", id); }
        } catch (SQLException e) { throw new IllegalStateException(e); }
    }

    @Override
    public List<Animal> findAll() {
        List<Animal> out = new ArrayList<>();
        try (Connection c = db.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM animals ORDER BY id")) {
            while (rs.next()) out.add(map(rs));
        } catch (SQLException e) { throw new IllegalStateException(e); }
        return out;
    }

    @Override
    public void update(Animal a) {
        String sql = "UPDATE animals SET species=?,name=?,age_in_months=?,gender=?,weight_kg=?,arrival_date=?,status=?,photo_path=?,"
                + "breed=?,dog_size=?,needs_daily_walk=?,indoor_only=?,litter_trained=?,cage_size_cm=?,neutered=?,can_fly=?,species_name=? WHERE id=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, a);
            ps.setInt(18, a.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new IllegalStateException(e); }
    }

    @Override
    public void delete(int id) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM animals WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new IllegalStateException(e); }
    }

    private void bind(PreparedStatement ps, Animal a) throws SQLException {
        ps.setString(1, a.getSpecies());
        ps.setString(2, a.getName());
        ps.setInt(3, a.getAgeInMonths());
        ps.setString(4, a.getGender().name());
        ps.setDouble(5, a.getWeightKg());
        ps.setString(6, a.getArrivalDate().toString());
        ps.setString(7, a.getStatus().name());
        ps.setString(8, a.getPhotoPath());
        for (int i = 9; i <= 17; i++) ps.setObject(i, null);
        if (a instanceof Dog d) {
            ps.setString(9, d.getBreed()); ps.setString(10, d.getSize().name()); ps.setBoolean(11, d.isNeedsDailyWalk());
        } else if (a instanceof Cat c) {
            ps.setBoolean(12, c.isIndoorOnly()); ps.setBoolean(13, c.isLitterTrained());
        } else if (a instanceof Rabbit r) {
            ps.setInt(14, r.getCageSizeCm()); ps.setBoolean(15, r.isNeutered());
        } else if (a instanceof Bird b) {
            ps.setBoolean(16, b.isCanFly()); ps.setString(17, b.getSpeciesName());
        }
    }

    private Animal map(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        int age = rs.getInt("age_in_months");
        Gender g = Gender.valueOf(rs.getString("gender"));
        double w = rs.getDouble("weight_kg");
        LocalDate arrival = LocalDate.parse(rs.getString("arrival_date"));
        Animal a = switch (rs.getString("species")) {
            case "Dog" -> new Dog(id, name, age, g, w, arrival, rs.getString("breed"),
                    DogSize.valueOf(rs.getString("dog_size")), rs.getBoolean("needs_daily_walk"));
            case "Cat" -> new Cat(id, name, age, g, w, arrival, rs.getBoolean("indoor_only"), rs.getBoolean("litter_trained"));
            case "Rabbit" -> new Rabbit(id, name, age, g, w, arrival, rs.getInt("cage_size_cm"), rs.getBoolean("neutered"));
            case "Bird" -> new Bird(id, name, age, g, w, arrival, rs.getBoolean("can_fly"), rs.getString("species_name"));
            default -> throw new SQLException("Spesies tidak dikenal");
        };
        a.setStatus(AnimalStatus.valueOf(rs.getString("status")));
        a.setPhotoPath(rs.getString("photo_path"));
        return a;
    }
}
