package OrderSystem.infrastructure;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabasePool {
    private static final Properties properties = new Properties();
    public static final HikariDataSource writeDataSource;
    public static final HikariDataSource readDataSource;

    static {
        try (InputStream input = DatabasePool.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (input != null) {
                properties.load(input);
            } else {
                throw new RuntimeException("Unable to find database.properties");
            }
        } catch (IOException ex) {
            throw new RuntimeException("Error loading database.properties", ex);
        }

        // 1. configuration for Master Pool
        HikariConfig writeConfig = new HikariConfig();
        writeConfig.setPoolName(properties.getProperty("db.write.poolName"));
        writeConfig.setJdbcUrl(properties.getProperty("db.write.url"));
        writeConfig.setUsername(properties.getProperty("db.write.username"));
        writeConfig.setPassword(properties.getProperty("db.write.password"));
        applyCommonSettings(writeConfig);

        writeDataSource = new HikariDataSource(writeConfig);

        // 2. configuration for Slave pool
        HikariConfig readConfig = new HikariConfig();
        readConfig.setPoolName(properties.getProperty("db.read.poolName"));
        readConfig.setJdbcUrl(properties.getProperty("db.read.url"));
        readConfig.setUsername(properties.getProperty("db.read.username"));
        readConfig.setPassword(properties.getProperty("db.read.password"));
        readConfig.setReadOnly(Boolean.parseBoolean(properties.getProperty("db.read.readOnly")));
        applyCommonSettings(readConfig);

        readDataSource = new HikariDataSource(readConfig);
    }

    public static java.sql.Connection getWriteConnection() throws java.sql.SQLException {
        return writeDataSource.getConnection();
    }

    public static java.sql.Connection getReadConnection() throws java.sql.SQLException {
        return readDataSource.getConnection();
    }

    public static void shutdown() {
        if (writeDataSource != null) {
            writeDataSource.close();
        }
        if (readDataSource != null) {
            readDataSource.close();
        }
    }

    private static void applyCommonSettings(HikariConfig config) {
        // 1. Time management
        config.setConnectionTimeout(Long.parseLong(properties.getProperty("db.pool.connectionTimeout")));
        config.setIdleTimeout(Long.parseLong(properties.getProperty("db.pool.idleTimeout")));
        config.setMaxLifetime(Long.parseLong(properties.getProperty("db.pool.maxLifetime")));

        // 2. Driver Optimization (Performance)
        config.addDataSourceProperty("cachePrepStmts", properties.getProperty("db.datasource.cachePrepStmts"));
        config.addDataSourceProperty("prepStmtCacheSize", properties.getProperty("db.datasource.prepStmtCacheSize"));
        config.addDataSourceProperty("prepStmtCacheSqlLimit", properties.getProperty("db.datasource.prepStmtCacheSqlLimit"));

        // 3. Security
        config.addDataSourceProperty("useServerPrepStmts", properties.getProperty("db.datasource.useServerPrepStmts"));
        config.addDataSourceProperty("useLocalSessionState", properties.getProperty("db.datasource.useLocalSessionState"));
    }
}
