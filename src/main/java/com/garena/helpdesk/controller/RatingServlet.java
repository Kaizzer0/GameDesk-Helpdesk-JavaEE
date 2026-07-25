package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.RatingRequest;
import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.exception.AppException;
import com.garena.helpdesk.exception.UnauthorizedException;
import com.garena.helpdesk.service.RatingService;
import java.io.IOException;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** URL: POST /api/tickets/{ticketId}/rating */
@WebServlet(urlPatterns = {"/api/ratings/*"})
public class RatingServlet extends BaseServlet {

    @EJB private RatingService ratingService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = currentUser(req);
        if (user == null) { writeError(resp, new UnauthorizedException("Vui long dang nhap")); return; }
        try {
            Long ticketId = Long.parseLong(req.getPathInfo().substring(1));
            RatingRequest body = readJsonBody(req, RatingRequest.class);
            ratingService.submitRating(ticketId, user.getId(), body.getScore(), body.getComment());
            writeOk(resp, "Cam on ban da danh gia", null);
        } catch (AppException e) {
            writeError(resp, e);
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }
}
