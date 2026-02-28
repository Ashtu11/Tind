package config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public class DatabaseConfig {
    private static final HikariDataSource dataSource;

    static {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl("jdbc:mysql://localhost:3306/tinder?useSSL=false&serverTimezone=UTC");
        cfg.setUsername("root");
        cfg.setPassword("root");

        cfg.setMaximumPoolSize(10);
        cfg.setMinimumIdle(2);
        cfg.setConnectionTimeout(10_000);

        dataSource = new HikariDataSource(cfg);
    }

    public static DataSource getDataSource() {
        return dataSource;
    }
}
