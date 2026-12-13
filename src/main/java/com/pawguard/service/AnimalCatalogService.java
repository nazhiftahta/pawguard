package com.pawguard.service;

import com.pawguard.model.animal.Animal;
import com.pawguard.repository.AnimalRepository;
import java.util.List;

/** Use-case layer for catalog operations and dashboard calculations (MVC Model side). */
public final class AnimalCatalogService {
    private final AnimalRepository animals;

    public AnimalCatalogService(AnimalRepository animals) { this.animals = animals; }

    public List<Animal> listAnimals() { return animals.findAll(); }
    public void add(Animal animal) { animals.save(animal); }
    public void delete(int id) { animals.delete(id); }

    public long countAvailable(List<Animal> values) {
        return values.stream().filter(Animal::isAvailableForAdoption).count();
    }

    public double monthlyCareCost(List<Animal> values) {
        return values.stream().mapToDouble(Animal::calculateMonthlyCareCost).sum();
    }
}
