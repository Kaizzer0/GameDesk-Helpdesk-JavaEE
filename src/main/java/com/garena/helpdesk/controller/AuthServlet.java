package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.LoginRequest;
import com.garena.helpdesk.dto.RegisterRequest;
import com.garena.helpdesk.dto.ResetPasswordRequest;
import com.garena.helpdesk.dto.VerifyOtpRequest;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.exception.AppException;
import com.garena.helpdesk.mapper.UserMapper;
import com.garena.helpdesk.service.AuthService;
import java.io.IOException;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Dang nhap / Dang ky + UC-05 Khoi phuc tai khoan.
 * Dinh tuyen theo action de gop nhieu endpoint lien quan vao 1 Servlet, giam so luong file
 * nhung van tach ro tung nhanh xu ly - phu hop voi nhom tinh nang co lien he chat che (Auth).
 * URL pattern: /api/auth/{action}
 */
@WebServlet(urlPatterns = {"/api/auth/*"})
public class AuthServlet extends BaseServlet {

    @EJB private AuthService authService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getPathInfo(); // vi du: /register, /login, /verify-email...
        try {
            if ("/register".equals(action)) {
                RegisterRequest body = readJsonBody(req, RegisterRequest.class);
                com.garena.helpdesk.validator.RequestValidator.validate(body);
                User user = authService.register(body.getEmail(), body.getPassword(), body.getFullName());
                writeOk(resp, "Dang ky thanh cong, vui long kiem tra email de xac minh", UserMapper.toDto(user));

            } else if ("/verify-email".equals(action)) {
                String token = req.getParameter("token");
                authService.verifyEmail(token);
                writeOk(resp, "Xac minh email thanh cong", null);

            } else if ("/login".equals(action)) {
                LoginRequest body = readJsonBody(req, LoginRequest.class);
                User user = authService.login(body.getEmail(), body.getPassword());
                HttpSession session = req.getSession(true);
                session.setAttribute(SESSION_USER_KEY, UserMapper.toDto(user));
                writeOk(resp, UserMapper.toDto(user));

            } else if ("/logout".equals(action)) {
                HttpSession session = req.getSession(false);
                if (session != null) session.invalidate();
                writeOk(resp, "Da dang xuat", null);

            } else if ("/forgot-password".equals(action)) {
                String email = req.getParameter("email");
                authService.forgotPassword(email);
                writeOk(resp, "Neu email ton tai, ma OTP da duoc gui", null);

            } else if ("/verify-otp".equals(action)) {
                VerifyOtpRequest body = readJsonBody(req, VerifyOtpRequest.class);
                String resetToken = authService.verifyOtp(body.getEmail(), body.getOtp());
                writeOk(resp, resetToken);

            } else if ("/reset-password".equals(action)) {
                ResetPasswordRequest body = readJsonBody(req, ResetPasswordRequest.class);
                authService.resetPassword(body.getResetToken(), body.getNewPassword());
                writeOk(resp, "Doi mat khau thanh cong", null);

            } else {
                resp.sendError(404, "Khong tim thay action: " + action);
            }
        } catch (AppException e) {
            writeError(resp, e);
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if ("/me".equals(req.getPathInfo())) {
            var user = currentUser(req);
            if (user == null) { resp.setStatus(401); return; }
            writeOk(resp, user);
        } else {
            resp.sendError(404);
        }
    }
}
