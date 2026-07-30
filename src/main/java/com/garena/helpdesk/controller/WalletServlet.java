package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.dto.WalletDTO;
import com.garena.helpdesk.dto.ApiResponse;
import com.garena.helpdesk.service.WalletService;
import java.io.IOException;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/wallet")
public class WalletServlet extends BaseServlet {

    @EJB
    private WalletService walletService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UserDTO user = currentUser(req);
        if (user == null) {
            writeJson(resp, 401, ApiResponse.error("Unauthenticated"));
            return;
        }

        try {
            WalletDTO wallet = walletService.getWalletDetails(user.getId());
            writeOk(resp, wallet);
        } catch (Exception ex) {
            writeUnexpectedError(resp, ex);
        }
    }
}
