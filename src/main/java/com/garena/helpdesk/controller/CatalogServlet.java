package com.garena.helpdesk.controller;

import com.garena.helpdesk.dao.GenericJpaDao;
import com.garena.helpdesk.entity.Game;
import com.garena.helpdesk.entity.TicketCategory;
import java.io.IOException;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cung cap danh muc dung chung cho form tao ticket (dropdown Game / Ticket Category) - tach rieng
 * khoi TicketServlet vi day la du lieu tra cuu (lookup data), khong phai nghiep vu ticket.
 * URL: GET /api/games | GET /api/ticket-categories
 */
@WebServlet(urlPatterns = {"/api/games", "/api/ticket-categories"})
public class CatalogServlet extends BaseServlet {

    @EJB private GenericJpaDao genericJpaDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if (req.getServletPath().equals("/api/games")) {
                writeOk(resp, genericJpaDao.findAll(Game.class));
            } else {
                writeOk(resp, genericJpaDao.findAll(TicketCategory.class));
            }
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }
}
