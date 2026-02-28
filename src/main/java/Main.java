import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import config.*;
import servlet.*;

public class Main {
    public static void main(String[] args) throws Exception {
        Server server = new Server(8080);

        ServletContextHandler ctx = new ServletContextHandler(ServletContextHandler.SESSIONS);
        ctx.setContextPath("/");


        ctx.addEventListener(new FreeMarkerListener());
        ctx.addEventListener(new DbInitListener());

        ctx.addServlet(new ServletHolder(new LoginServlet()), "/login");
        ctx.addServlet(new ServletHolder(new RegistrationServlet()), "/registration");
        ctx.addServlet(new ServletHolder(new RegistrationServlet()), "/registration/create");
        ctx.addServlet(new ServletHolder(new ProfileServlet()), "/users");
        ctx.addServlet(new ServletHolder(new LikedServlet()), "/liked");
        ctx.addServlet(new ServletHolder(new MessagesServlet()), "/messages/*");
        ctx.addServlet(new ServletHolder(new LogoutServlet()), "/logout");

        ctx.addFilter(AuthFilter.class, "/users", null);
        ctx.addFilter(AuthFilter.class, "/liked", null);
        ctx.addFilter(AuthFilter.class, "/messages/*", null);

        server.setHandler(ctx);
        server.start();
        server.join();
    }
}