package com.pawguard.web;

import com.pawguard.repository.AnimalRepository;
import com.pawguard.repository.DatabaseManager;
import com.pawguard.repository.OperationsRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Ekspor rekap operasional untuk pengelola shelter. */
@WebServlet("/admin/export")
public final class ExportServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request,HttpServletResponse response) throws IOException {
        DatabaseManager db=new DatabaseManager();
        String kind=request.getParameter("kind");
        if(!"animals".equals(kind) && !"applications".equals(kind)) { response.sendError(400); return; }
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition","attachment; filename=pawguard-"+kind+".csv");
        var out=response.getWriter();
        if(kind.equals("animals")) {
            out.println("ID,Nama,Spesies,Usia bulan,Berat kg,Status,Biaya harian");
            for(var a:new AnimalRepository(db).findAll()) out.println(a.getId()+","+csv(a.getName())+","+csv(a.getSpecies())+","+a.getAgeInMonths()+","+a.getWeightKg()+","+csv(a.getStatus().name())+","+a.calculateDailyCareCost());
        } else {
            out.println("ID,Hewan,Pemohon,Tanggal,Skor,Status,Catatan");
            for(var a:new OperationsRepository(db).applications(null)) out.println(a.getId()+","+csv(a.getAnimal())+","+csv(a.getApplicant())+","+a.getDate()+","+a.getScore()+","+csv(a.getStatus())+","+csv(a.getNote()));
        }
    }
    private static String csv(String value) {
        if(value==null)return "\"\"";
        return "\""+value.replace("\"","\"\"")+"\"";
    }
}
