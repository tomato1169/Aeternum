package aeternum.DataBase;

import aeternum.Aeternum;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import me.lucko.spark.paper.proto.SparkProtos;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;

public class DataBaseConnection {

    private final HikariDataSource dataSource;

    private static final String USERNAME = "смсмсчм";
    private static final String PASSWORD = "";
    private static final String JDBC_URL = "";
    private static final long CONNECTION_TIMEOUT = 500_000L;
    private static final int MAX_POOL_SIZE = 20;


    public DataBaseConnection() {
        File configYML = new File(Aeternum.getInstance().getDataFolder() + File.separator + "config.yml");
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(JDBC_URL);
        config.setUsername(USERNAME);
        config.setPassword(PASSWORD);
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setConnectionTimeout(CONNECTION_TIMEOUT);
        config.setMaximumPoolSize(MAX_POOL_SIZE);
        config.setAutoCommit(true);

        this.dataSource = new HikariDataSource(config);
    }


    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public boolean isConnected() {
        return dataSource != null && !dataSource.isClosed();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}