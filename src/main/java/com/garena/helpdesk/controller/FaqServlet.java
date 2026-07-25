package com.garena.helpdesk.controller;

import java.io.IOException;
import jakarta.ejb.EJB;
import com.garena.helpdesk.service.FaqService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Thu vien FAQ tu-phuc-vu (bo sung theo Figma UI). URL: /api/faq/*  GET(?keyword=&category=) | GET /{id} */
@WebServlet(urlPatterns = {"/api/faq/*"})
public class FaqServlet extends BaseServlet {

    @EJB private FaqService faqService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                writeOk(resp, faqService.search(req.getParameter("keyword"), req.getParameter("category")));
            } else {
                Long id = Long.parseLong(pathInfo.substring(1));
                writeOk(resp, faqService.getAndTrackView(id));
            }
        } catch (Exception e) { writeUnexpectedError(resp, e); }
    }
}
