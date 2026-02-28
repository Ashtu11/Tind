package servlet;

import config.DatabaseConfig;
import freemarker.template.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import repo.UserRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/messages/*")
public class MessagesServlet extends HttpServlet {

    private UserRepository repo;

    @Override
    public void init() {
        repo = new UserRepository(DatabaseConfig.getDataSource());
    }

    private Configuration cfg() {
        return (Configuration) getServletContext().getAttribute("freemarkerConfig");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Dialog id missing");
            return;
        }

        int dialogId = Integer.parseInt(pathInfo.substring(1));
        int currentUserId = (Integer) req.getSession(false).getAttribute("userId");

        List<Map<String, Object>> messages;
        try {
            messages = repo.getMessages(dialogId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        Map<String, Object> model = new HashMap<>();
        model.put("messages", messages);
        model.put("currentUserId", currentUserId);
        model.put("dialogId", dialogId);
        model.put("isEmpty", messages.isEmpty());
        model.put("request", req);

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        try {
            Template t = cfg().getTemplate("messages.ftl");
            t.process(model, resp.getWriter());
        } catch (TemplateException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        int dialogId = Integer.parseInt(pathInfo.substring(1));
        int currentUserId = (Integer) req.getSession(false).getAttribute("userId");

        String message = req.getParameter("message");
        if (message == null || message.trim().isEmpty()) {
            resp.sendRedirect(req.getRequestURI());
            return;
        }

        try {
            repo.sendMessage(dialogId, currentUserId, message.trim());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        resp.sendRedirect(req.getRequestURI());
    }
}
