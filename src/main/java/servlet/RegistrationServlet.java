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

@WebServlet(urlPatterns = {"/registration", "/registration/create"})
public class RegistrationServlet extends HttpServlet {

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
        String firstname = req.getParameter("firstname");
        String lastname = req.getParameter("lastname");
        String photo = req.getParameter("photourl");

        if (username == null || username.isBlank()
                || pass == null || pass.length() < 3
                || firstname == null || firstname.isBlank()
                || lastname == null || lastname.isBlank()
                || photo == null || photo.isBlank()) {

            Map<String, Object> model = new HashMap<>();
            model.put("error", "Invalid inputs (password >= 3, all fields required)");
            render(req, resp, model);
            return;
        }

        String hash = BCrypt.hashpw(pass, BCrypt.gensalt());

        try {
            userRepository.saveUser(new User(0, username, hash, firstname, lastname, photo));
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> model = new HashMap<>();
            model.put("error", e.getMessage());
            render(req, resp, model);
            return;
        }

        resp.sendRedirect("/login");
    }

    private void render(HttpServletRequest req, HttpServletResponse resp, Map<String, Object> model) throws IOException {
        resp.setContentType("text/html; charset=UTF-8");
        try {
            Template t = cfg().getTemplate("registration.ftl");
            model.put("request", req);
            t.process(model, resp.getWriter());
        } catch (TemplateException e) {
            throw new IOException(e);
        }
    }
}
