package com.pawguard.service;

import com.pawguard.model.animal.Animal;
import java.util.Collection;

/** Kalkulasi terpusat; daftar hewan adalah koleksi polimorfik. */
public final class CareCostService {
    public static final int DAYS_PER_MONTH = 30;
    private CareCostService() { }
    public static double daily(Animal animal) { return animal.calculateDailyCareCost(); }
    public static double monthly(Animal animal) { return daily(animal) * DAYS_PER_MONTH; }
    public static double monthlyTotal(Collection<? extends Animal> animals) {
        return animals.stream().mapToDouble(CareCostService::monthly).sum();
    }
}
