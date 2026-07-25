package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.ApiResponse;
import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.exception.AppException;
import com.garena.helpdesk.util.JsonUtil;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Lop cha dung chung cho moi Servlet REST-JSON (dung cho cac man hinh AJAX). Cac trang JSP thuan
 * (dieu huong nhieu trang) khong bat buoc phai ke thua lop nay.
 * Xac thuc dua tren HttpSession (khong dung JWT) - phu hop kien truc JSP/Servlet MVC truyen thong.
 */
public abstract class BaseServlet extends HttpServlet {

    protected static final Logger LOGGER = Logger.getLogger(BaseServlet.class.getName());
    public static final String SESSION_USER_KEY = "CURRENT_USER";

    protected void writeJson(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson(body));
    }

    protected void writeOk(HttpServletResponse resp, Object data) throws IOException {
    writeJson(resp, HttpServletResponse.SC_OK, ApiResponse.ok(data));
}

protected void writeOk(HttpServletResponse resp, String message, Object data) throws IOException {
    writeJson(resp, HttpServletResponse.SC_OK, ApiResponse.ok(message, data));
}

    protected void writeError(HttpServletResponse resp, AppException ex) throws IOException {
        writeJson(resp, ex.getHttpStatus(), ApiResponse.error(ex.getMessage()));
    }

    protected void writeUnexpectedError(HttpServletResponse resp, Exception ex) throws IOException {
        LOGGER.log(Level.SEVERE, "Loi khong xac dinh", ex);
        writeJson(resp, 500, ApiResponse.error("Da co loi xay ra, vui long thu lai sau"));
    }

    protected <T> T readJsonBody(HttpServletRequest req, Class<T> type) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        try (var reader = req.getReader()) {
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        return JsonUtil.fromJson(sb.toString(), type);
    }

    protected UserDTO currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        return (UserDTO) session.getAttribute(SESSION_USER_KEY);
    }

    protected Long currentUserId(HttpServletRequest req) {
        UserDTO u = currentUser(req);
        return u == null ? null : u.getId();
    }
}
