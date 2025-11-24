package main.java.com.financeapp.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DBUtil {
    private static HikariDataSource ds;

    static {
        try (InputStream is = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            Properties props = new Properties();
            props.load(is);

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(props.getProperty("jdbc.url"));
            config.setUsername(props.getProperty("jdbc.username"));
            config.setPassword(props.getProperty("jdbc.password"));
            config.setDriverClassName(props.getProperty("jdbc.driverClassName"));

            String max = props.getProperty("maximumPoolSize");
            if (max != null && !max.isBlank()) config.setMaximumPoolSize(Integer.parseInt(max));
            String min = props.getProperty("minimumIdle");
            if (min != null && !min.isBlank()) config.setMinimumIdle(Integer.parseInt(min));

            ds = new HikariDataSource(config);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load db.properties: " + e.getMessage());
        }
    }

    public static DataSource getDataSource() {
        return ds;
    }
}