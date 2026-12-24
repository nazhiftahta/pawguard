package com.pawguard.web;

import com.pawguard.enums.*;
import com.pawguard.model.person.*;
import com.pawguard.repository.*;
import com.pawguard.service.AdoptionMatchingService;
import com.pawguard.util.SessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;

/** Controller alur operasional untuk halaman admin, dokter, relawan, dan adopter. */
@WebServlet(urlPatterns={"/admin/operations", "/vet/records", "/volunteer/tasks", "/profile/edit", "/adoptions/applications"})
public final class OperationsServlet extends HttpServlet {
    private final DatabaseManager db = new DatabaseManager();
    private final OperationsRepository operations = new OperationsRepository(db);
    private final AnimalRepository animals = new AnimalRepository(db);
    private final UserRepository users = new UserRepository(db);
    private final LifestyleProfileRepository profiles = new LifestyleProfileRepository(db);

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        var current=SessionManager.getCurrentUser(req);
        String path=req.getServletPath();
        req.setAttribute("currentUser",current);
        req.setAttribute("csrfToken",WebSupport.csrfToken(req));
        req.setAttribute("page",path);
        req.setAttribute("animals",animals.findAll());
        if(path.equals("/admin/operations") || path.equals("/volunteer/tasks")) req.setAttribute("tasks",operations.tasks());
        if(path.equals("/admin/operations") || path.equals("/vet/records")) req.setAttribute("records",operations.medical());
        if(path.equals("/admin/operations")) req.setAttribute("applications",operations.applications(null));
        if(path.equals("/admin/operations")) {
            var counts=new java.util.EnumMap<AnimalStatus,Long>(AnimalStatus.class);
            for(AnimalStatus status:AnimalStatus.values()) counts.put(status,animals.findAll().stream().filter(a->a.getStatus()==status).count());
            req.setAttribute("counts",counts);
            req.setAttribute("capacity",operations.capacity());
            req.setAttribute("pendingTasks",operations.tasks().stream().filter(t->!t.getStatus().equals("DONE")).count());
            req.setAttribute("dueVaccines",operations.medical().stream().filter(r->r.getType().equals("VACCINATION") && r.getNextDue()!=null && !r.getNextDue().isAfter(LocalDate.now().plusDays(14))).toList());
        }
        if(path.equals("/adoptions/applications")) {
            req.setAttribute("applications",operations.applications(current.getId()));
            Adopter adopter=adopter(current.getId());
            req.setAttribute("profile",adopter.getProfile());
            req.setAttribute("ranked",AdoptionMatchingService.rank(animals.findAll(),adopter));
            var scores=new java.util.HashMap<Integer,Integer>();
            for(var animal:animals.findAll()) scores.put(animal.getId(),AdoptionMatchingService.score(animal,adopter));
            req.setAttribute("scores",scores);
        }
        if(path.equals("/profile/edit")) req.setAttribute("profile",adopter(current.getId()).getProfile());
        req.setAttribute("notice",req.getSession().getAttribute("operationsNotice"));
        req.getSession().removeAttribute("operationsNotice");
        req.getRequestDispatcher("/WEB-INF/views/operations.jsp").forward(req,res);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        var current=SessionManager.getCurrentUser(req);
        try {
            String path=req.getServletPath(), action=required(req,"action");
            // Setiap aksi dibatasi oleh jalur dan peran yang sesuai.
            switch(path+":"+action) {
                case "/admin/operations:task" -> operations.createTask(id(req,"animalId"),required(req,"title"),
                        TaskType.valueOf(required(req,"type")),LocalDate.parse(required(req,"due")));
                case "/admin/operations:review" -> operations.review(id(req,"applicationId"),current.getId(),
                        "approve".equals(required(req,"decision")),required(req,"note"));
                case "/vet/records:medical" -> {
                    int animal=id(req,"animalId"); RecordType type=RecordType.valueOf(required(req,"type"));
                    if(type==RecordType.VACCINATION && !(animals.findById(animal) instanceof com.pawguard.contracts.Vaccinable))
                        throw new IllegalArgumentException("Spesies ini tidak mendukung jadwal imunisasi.");
                    LocalDate date=LocalDate.parse(required(req,"date"));
                    LocalDate next=req.getParameter("next")==null || req.getParameter("next").isBlank()?null:LocalDate.parse(req.getParameter("next"));
                    if(next!=null && next.isBefore(date)) throw new IllegalArgumentException("Jadwal berikutnya mendahului tanggal catatan.");
                    operations.addMedical(animal,current.getId(),date,type,required(req,"description"),next);
                }
                case "/volunteer/tasks:claim" -> operations.claimTask(id(req,"taskId"),current.getId());
                case "/volunteer/tasks:complete" -> operations.completeTask(id(req,"taskId"),current.getId(),id(req,"minutes"));
                case "/profile/edit:profile" -> profiles.save(current.getId(),new LifestyleProfile(
                        HousingType.valueOf(required(req,"housing")),id(req,"area"),req.getParameter("yard")!=null,
                        id(req,"experience"),Double.parseDouble(required(req,"hours")),req.getParameter("children")!=null,req.getParameter("pets")!=null));
                case "/adoptions/applications:submit" -> operations.submit(adopter(current.getId()),id(req,"animalId"));
                default -> throw new IllegalArgumentException("Aksi tidak tersedia.");
            }
            req.getSession().setAttribute("operationsNotice","Perubahan berhasil disimpan.");
        } catch(RuntimeException e) {
            req.getSession().setAttribute("operationsNotice", e instanceof IllegalArgumentException || e instanceof IllegalStateException
                    ? "Operasi gagal. Periksa data dan status terbaru." : "Operasi gagal.");
        }
        res.sendRedirect(req.getContextPath()+req.getServletPath());
    }
    private Adopter adopter(int id) {
        if(!(users.findById(id) instanceof Adopter a)) throw new IllegalArgumentException("Akun tidak sesuai.");
        try { a.updateLifestyleProfile(profiles.findByAdopterId(id)); }
        catch(com.pawguard.exception.DataNotFoundException ignored) { }
        return a;
    }
    private static String required(HttpServletRequest r,String key) {
        String value=r.getParameter(key); if(value==null || value.isBlank()) throw new IllegalArgumentException("Field wajib diisi.");
        return value.trim();
    }
    private static int id(HttpServletRequest r,String key) {
        int value=Integer.parseInt(required(r,key)); if(value<=0)throw new IllegalArgumentException("Nilai harus positif."); return value;
    }
}
