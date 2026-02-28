package servlet;

import config.DatabaseConfig;
import freemarker.template.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.User;
import org.mindrot.jbcrypt.BCrypt;
import repo.UserRepository;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UserRepository userRepository;

    @Override
    public void init() {
        userRepository = new UserRepository(DatabaseConfig.getDataSource());
    }

    private Configuration cfg() {
        return (Configuration) getServletContext().getAttribute("freemarkerConfig");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        render(req, resp, new HashMap<>());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String username = req.getParameter("username");
        String pass = req.getParameter("password");

        try {
            User user = userRepository.findByUsername(username);

            if (user != null && BCrypt.checkpw(pass, user.getPasswordHash())) {
                HttpSession session = req.getSession(true);
                session.setAttribute("userId", user.getId());
                session.setAttribute("user", user.getUsername());

                resp.sendRedirect("/users");
                return;
            }
        } catch (Exception ignored) { }

        Map<String, Object> model = new HashMap<>();
        model.put("error", "Invalid credentials");
        render(req, resp, model);
    }

    private void render(HttpServletRequest req, HttpServletResponse resp, Map<String, Object> model) throws IOException {
        resp.setContentType("text/html; charset=UTF-8");
        try {
            Template t = cfg().getTemplate("login.ftl");
            model.put("request", req);
            t.process(model, resp.getWriter());
        } catch (TemplateException e) {
            throw new IOException(e);
        }
    }
}
