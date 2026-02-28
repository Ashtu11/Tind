package servlet;

import config.DatabaseConfig;
import freemarker.template.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.User;
import repo.UserRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/users")
public class ProfileServlet extends HttpServlet {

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

        HttpSession session = req.getSession(false);
        int currentUserId = (Integer) session.getAttribute("userId");

        Integer profileIndex = (Integer) session.getAttribute("profileIndex");
        if (profileIndex == null) profileIndex = 0;

        List<User> users;
        try {
            users = repo.getAllUsersExcept(currentUserId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        Map<String, Object> model = new HashMap<>();

        if (users.isEmpty()) {
            model.put("noProfiles", true);
            render(req, resp, model, null);
            return;
        }

        if (profileIndex >= users.size()) {
            resp.sendRedirect("/liked");
            return;
        }

        User profile = users.get(profileIndex);

        model.put("noProfiles", false);
        render(req, resp, model, profile);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);

        int currentUserId = (Integer) session.getAttribute("userId");

        Integer profileIndex = (Integer) session.getAttribute("profileIndex");
        if (profileIndex == null) profileIndex = 0;

        List<User> users;
        try {
            users = repo.getAllUsersExcept(currentUserId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        if (users.isEmpty()) {
            resp.sendRedirect("/liked");
            return;
        }

        if (profileIndex >= users.size()) {
            resp.sendRedirect("/liked");
            return;
        }

        User profile = users.get(profileIndex);

        boolean choice = Boolean.parseBoolean(req.getParameter("choice"));

        try {
            repo.saveLike(currentUserId, profile.getId(), choice);

            if (choice && repo.isMatch(currentUserId, profile.getId())) {
                repo.getOrCreateDialog(currentUserId, profile.getId());
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        session.setAttribute("profileIndex", profileIndex + 1);
        resp.sendRedirect("/users");
    }

    private void render(HttpServletRequest req, HttpServletResponse resp, Map<String, Object> model, User profile)
            throws IOException {

        model.put("profile", profile);
        model.put("request", req);

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        try {
            Template t = cfg().getTemplate("users.ftl");
            t.process(model, resp.getWriter());
        } catch (TemplateException e) {
            throw new IOException(e);
        }
    }
}
