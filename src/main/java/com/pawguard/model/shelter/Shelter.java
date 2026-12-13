package com.pawguard.model.shelter;

import com.pawguard.enums.AnimalStatus;
import com.pawguard.model.animal.Animal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.pawguard.exception.ShelterFullException;

/** Shelter; agregasi terhadap Animal. (Nazhif) */
public class Shelter {
    private String name;
    private String address;
    private int capacity;
    private final List<Animal> animals = new ArrayList<>();

    public Shelter(String name, String address, int capacity) {
        this.name = name;
        this.address = address;
        setCapacity(capacity);
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Kapasitas harus positif");
        this.capacity = capacity;
    }
    public List<Animal> getAnimals() { return Collections.unmodifiableList(animals); }

    /** @return false bila kapasitas penuh */
    public boolean addAnimal(Animal a) {
        if (a == null) throw new IllegalArgumentException("Hewan wajib diisi");
        if (animals.size() >= capacity) throw new ShelterFullException("Shelter " + name + " penuh (" + capacity + ")");
        return animals.add(a);
    }

    public void removeAnimal(Animal a) { animals.remove(a); }

    public double getOccupancyRate() { return animals.size() * 100.0 / capacity; }

    public int countByStatus(AnimalStatus s) {
        return (int) animals.stream().filter(a -> a.getStatus() == s).count();
    }
}
