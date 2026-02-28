package servlet;

import config.DatabaseConfig;
import freemarker.template.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import repo.UserRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/liked")
public class LikedServlet extends HttpServlet {

    private UserRepository repo;

    @Override
    public void init() {
        repo = new UserRepository(DatabaseConfig.getDataSource());
    }

    private Configuration cfg() {
        return (Configuration) getServletContext().getAttribute("freemarkerConfig");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        int userId = (Integer) session.getAttribute("userId");

        List<Map<String, Object>> dialogs;
        try {
            dialogs = repo.getDialogsForUser(userId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        Map<String, Object> model = new HashMap<>();
        model.put("liked", dialogs);
        model.put("isEmpty", dialogs.isEmpty());
        model.put("request", req);

        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html");

        try {
            Template t = cfg().getTemplate("liked.ftl");
            t.process(model, resp.getWriter());
        } catch (TemplateException e) {
            throw new RuntimeException(e);
        }
    }
}
