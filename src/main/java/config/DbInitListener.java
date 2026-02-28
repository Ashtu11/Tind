package config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import repo.UserRepository;

@WebListener
public class DbInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            UserRepository repo = new UserRepository(DatabaseConfig.getDataSource());
            repo.createTables();
            System.out.println("DB tables ensured");
        } catch (Exception e) {
            System.out.println("DB init error: " + e.getMessage());
        }
    }
}
