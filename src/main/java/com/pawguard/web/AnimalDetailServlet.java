package com.pawguard.web;

import com.pawguard.repository.*;
import com.pawguard.service.AdoptionMatchingService;
import com.pawguard.model.person.Adopter;
import com.pawguard.util.SessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Halaman profil hewan dengan informasi perawatan dan skor untuk adopter. */
@WebServlet("/animal")
public final class AnimalDetailServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request,HttpServletResponse response) throws ServletException,IOException {
        var db=new DatabaseManager();
        try {
            int id=Integer.parseInt(request.getParameter("id"));
            var animal=new AnimalRepository(db).findById(id);
            var user=SessionManager.getCurrentUser(request);
            boolean admin=user!=null && user.getRole()==com.pawguard.enums.Role.ADMIN;
            if(!admin && !animal.isAvailableForAdoption()) { response.sendError(404); return; }
            request.setAttribute("animal",animal);
            request.setAttribute("dailyCost",animal.calculateDailyCareCost());
            request.setAttribute("monthlyCost",animal.calculateMonthlyCareCost());
            request.setAttribute("adopter",user!=null && user.getRole()==com.pawguard.enums.Role.ADOPTER);
            if(user!=null && user.getRole()==com.pawguard.enums.Role.ADOPTER) {
                var person=(Adopter)new UserRepository(db).findById(user.getId());
                try { person.updateLifestyleProfile(new LifestyleProfileRepository(db).findByAdopterId(user.getId())); }
                catch(com.pawguard.exception.DataNotFoundException ignored) { }
                if(person.getProfile()!=null) request.setAttribute("score",AdoptionMatchingService.score(animal,person));
            }
            request.getRequestDispatcher("/WEB-INF/views/animal-detail.jsp").forward(request,response);
        } catch(NumberFormatException | com.pawguard.exception.DataNotFoundException e) { response.sendError(404); }
    }
}
