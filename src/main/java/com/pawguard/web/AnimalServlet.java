package com.pawguard.web;

import com.pawguard.enums.DogSize;
import com.pawguard.enums.Gender;
import com.pawguard.enums.AnimalStatus;
import com.pawguard.model.animal.*;
import com.pawguard.model.person.AuthenticatedUser;
import com.pawguard.enums.Role;
import com.pawguard.repository.AnimalRepository;
import com.pawguard.repository.DatabaseManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import com.pawguard.service.AnimalCatalogService;
import com.pawguard.service.AuthenticationService;
import com.pawguard.repository.UserRepository;
import com.pawguard.util.SessionManager;

/** Servlet untuk katalog serta operasi create/read/delete hewan. */
@WebServlet(urlPatterns = "/animals")
public final class AnimalServlet extends HttpServlet {
    private AnimalCatalogService catalog;

    @Override public void init() throws ServletException {
        try {
            DatabaseManager database = new DatabaseManager();
            database.initSchema();
            new AuthenticationService(new UserRepository(database)).createBootstrapAdminIfConfigured();
            catalog = new AnimalCatalogService(new AnimalRepository(database));
        } catch (RuntimeException e) {
            throw new ServletException("PawGuard gagal menyiapkan database MySQL", e);
        }
    }

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        request.setAttribute("currentUser", SessionManager.getCurrentUser(request));
        request.setAttribute("canManageCatalog", SessionManager.getCurrentUser(request) != null
                && SessionManager.getCurrentUser(request).getRole() == Role.ADMIN);
        request.setAttribute("csrfToken", WebSupport.csrfToken(request));
        Object flash = request.getSession().getAttribute("flashNotice");
        if (flash != null) {
            request.setAttribute("notice", flash);
            request.getSession().removeAttribute("flashNotice");
        }
        render(request, response, null);
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        AuthenticatedUser currentUser = SessionManager.getCurrentUser(request);
        if (currentUser == null) { response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Login diperlukan."); return; }
        if (currentUser.getRole() != Role.ADMIN) { response.sendError(HttpServletResponse.SC_FORBIDDEN, "Hanya admin shelter yang dapat mengelola katalog."); return; }
        try {
            String action = request.getParameter("action");
            if ("delete".equals(action)) {
                catalog.delete(parseId(request.getParameter("id")));
                request.getSession().setAttribute("flashNotice", "Data hewan berhasil dihapus.");
                response.sendRedirect(request.getContextPath() + "/animals");
                return;
            }
            if ("update".equals(action)) {
                Animal existing = new AnimalRepository(new DatabaseManager()).findById(parseId(request.getParameter("id")));
                Animal updated = fromForm(request);
                if (!existing.getSpecies().equals(updated.getSpecies())) throw new IllegalArgumentException("Spesies tidak dapat diubah.");
                updated.setId(existing.getId());
                updated.setArrivalDate(existing.getArrivalDate());
                updated.setStatus(AnimalStatus.valueOf(required(request, "status")));
                updated.setPhotoPath(existing.getPhotoPath());
                new AnimalRepository(new DatabaseManager()).update(updated);
                request.getSession().setAttribute("flashNotice", "Profil hewan berhasil diperbarui.");
                response.sendRedirect(request.getContextPath() + "/animals");
                return;
            }
            if (!"add".equals(action)) throw new IllegalArgumentException("Aksi tidak dikenali.");
            Animal animal = fromForm(request);
            catalog.add(animal);
            request.getSession().setAttribute("flashNotice", "Data hewan berhasil disimpan.");
            response.sendRedirect(request.getContextPath() + "/animals");
        } catch (RuntimeException e) {
            render(request, response, e.getMessage());
        }
    }

    private Animal fromForm(HttpServletRequest request) {
        String name = required(request, "name");
        int age = Integer.parseInt(required(request, "ageInMonths"));
        double weight = Double.parseDouble(required(request, "weightKg"));
        Gender gender = Gender.valueOf(required(request, "gender"));
        String species = required(request, "species");
        return switch (species) {
            case "Dog" -> new Dog(0, name, age, gender, weight, LocalDate.now(),
                    valueOr(request.getParameter("breed"), "Campuran"),
                    DogSize.valueOf(valueOr(request.getParameter("dogSize"), "MEDIUM")), checked(request, "needsDailyWalk"));
            case "Cat" -> new Cat(0, name, age, gender, weight, LocalDate.now(),
                    checked(request, "indoorOnly"), checked(request, "litterTrained"));
            case "Rabbit" -> new Rabbit(0, name, age, gender, weight, LocalDate.now(),
                    Integer.parseInt(valueOr(request.getParameter("cageSizeCm"), "100")), checked(request, "neutered"));
            case "Bird" -> new Bird(0, name, age, gender, weight, LocalDate.now(),
                    checked(request, "canFly"), valueOr(request.getParameter("birdSpecies"), "Burung"));
            default -> throw new IllegalArgumentException("Pilih spesies hewan yang valid.");
        };
    }

    private static String required(HttpServletRequest request, String key) {
        String value = request.getParameter(key);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Field " + key + " wajib diisi.");
        return value.trim();
    }
    private static String valueOr(String value, String fallback) { return value == null || value.isBlank() ? fallback : value.trim(); }
    private static boolean checked(HttpServletRequest request, String key) { return "true".equals(request.getParameter(key)); }
    private static int parseId(String value) { int id = Integer.parseInt(value); if (id <= 0) throw new IllegalArgumentException("ID tidak valid."); return id; }

    private void render(HttpServletRequest request, HttpServletResponse response, String error)
            throws ServletException, IOException {
        List<Animal> allAnimals = catalog.listAnimals();
        List<Animal> animals = allAnimals;
        boolean admin = SessionManager.getCurrentUser(request) != null && SessionManager.getCurrentUser(request).getRole() == Role.ADMIN;
        if (!admin) animals = animals.stream().filter(Animal::isAvailableForAdoption).toList();
        if (admin && request.getParameter("edit") != null) {
            int id = parseId(request.getParameter("edit"));
            allAnimals.stream().filter(a -> a.getId() == id).findFirst().ifPresent(a -> request.setAttribute("editing", a));
        }
        String status = request.getParameter("status"), age = request.getParameter("ageFilter");
        if (admin && status != null && !status.isBlank()) animals = animals.stream().filter(a -> a.getStatus().name().equals(status)).toList();
        if (age != null && !age.isBlank()) animals = animals.stream().filter(a -> switch(age) {
            case "young" -> a.getAgeInMonths() < 12;
            case "adult" -> a.getAgeInMonths() >= 12 && a.getAgeInMonths() < 84;
            case "senior" -> a.getAgeInMonths() >= 84;
            default -> true;
        }).toList();
        String q = request.getParameter("q");
        String species = request.getParameter("species");
        if (q != null && !q.isBlank()) {
            String needle = q.trim().toLowerCase(java.util.Locale.ROOT);
            animals = animals.stream().filter(a -> a.getName().toLowerCase(java.util.Locale.ROOT).contains(needle)
                    || a.getSpecies().toLowerCase(java.util.Locale.ROOT).contains(needle)).toList();
        }
        if (species != null && !species.isBlank() && !"all".equals(species)) {
            animals = animals.stream().filter(a -> a.getSpecies().equalsIgnoreCase(species)).toList();
        }
        request.setAttribute("animals", animals);
        request.setAttribute("totalAnimals", animals.size());
        request.setAttribute("availableAnimals", catalog.countAvailable(animals));
        request.setAttribute("monthlyCareCost", catalog.monthlyCareCost(animals));
        request.setAttribute("searchQuery", q == null ? "" : q);
        request.setAttribute("selectedSpecies", species == null ? "all" : species);
        request.setAttribute("currentUser", SessionManager.getCurrentUser(request));
        request.setAttribute("canManageCatalog", SessionManager.getCurrentUser(request) != null
                && SessionManager.getCurrentUser(request).getRole() == Role.ADMIN);
        request.setAttribute("csrfToken", WebSupport.csrfToken(request));
        if (error != null) request.setAttribute("error", error);
        request.getRequestDispatcher("/WEB-INF/views/animals.jsp").forward(request, response);
    }
}
