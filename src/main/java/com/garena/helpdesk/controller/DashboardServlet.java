package com.garena.helpdesk.controller;

import com.garena.helpdesk.service.DashboardService;
import java.io.IOException;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** URL: GET /api/dashboard/stats */
@WebServlet(urlPatterns = {"/api/dashboard/*"})
public class DashboardServlet extends BaseServlet {

    @EJB private DashboardService dashboardService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try { writeOk(resp, dashboardService.getStats()); }
        catch (Exception e) { writeUnexpectedError(resp, e); }
    }
}
