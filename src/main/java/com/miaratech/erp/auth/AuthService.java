package com.miaratech.erp.auth;

import com.miaratech.erp.db.Database;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final DataSource dataSource;

    public AuthService() {
        this.dataSource = Database.getDataSource();
    }

    public Session authenticate(String username, String password) throws Exception {
        // Case-insensitive username match, ignoring leading/trailing spaces
        String sql = "select id, password, full_name, status from app_user where lower(username) = lower(?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username == null ? null : username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    log.warn("Auth failed: user not found '{}'.", username);
                    return null;
                }
                String stored = rs.getString("password");
                String status = rs.getString("status");
                String fullName = rs.getString("full_name");
                int userId = rs.getInt("id");

                if (!"active".equalsIgnoreCase(status)) {
                    throw new IllegalStateException("Compte inactif. Contactez l'administrateur.");
                }

                // Plain-text check for now (to be replaced with bcrypt)
                if (!stored.equals(password)) {
                    log.warn("Auth failed: bad password for user '{}' (storedLen={}, inputLen={}).", username, stored==null?"null":stored.length(), password==null?"null":password.length());
                    return null;
                }

                Set<String> roles = fetchRoles(conn, userId);
                log.info("Auth success for '{}' with roles {}", username, roles);
                return new Session(userId, username, fullName, roles);
            }
        }
    }

    private Set<String> fetchRoles(Connection conn, int userId) throws Exception {
        Set<String> roles = new HashSet<>();
        try (PreparedStatement ps = conn.prepareStatement("select role from user_role where user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    roles.add(rs.getString(1));
                }
            }
        }
        return roles;
    }
}
