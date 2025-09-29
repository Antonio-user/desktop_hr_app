package com.miaratech.erp.db;

import com.miaratech.erp.config.Config;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public class Database {
    private static HikariDataSource dataSource;

    public static void init(Config cfg) {
        HikariConfig hc = new HikariConfig();
        hc.setJdbcUrl(cfg.dbUrl);
        hc.setUsername(cfg.dbUser);
        hc.setPassword(cfg.dbPassword);
        hc.setMaximumPoolSize(10);
        hc.setMinimumIdle(2);
        hc.setPoolName("MiaraTechPool");
        hc.setDriverClassName("org.postgresql.Driver");
        dataSource = new HikariDataSource(hc);
    }

    public static DataSource getDataSource() {
        if (dataSource == null) throw new IllegalStateException("Database not initialized");
        return dataSource;
    }
}
