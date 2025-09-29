package com.miaratech.erp.auth;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Session {
    private static Session current;

    private final int userId;
    private final String username;
    private final String fullName;
    private final Set<String> roles;

    public Session(int userId, String username, String fullName, Set<String> roles) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.roles = new HashSet<>(roles);
    }

    public static void set(Session session) { current = session; }
    public static Session get() { return current; }
    public static void clear() { current = null; }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public Set<String> getRoles() { return Collections.unmodifiableSet(roles); }

    public boolean hasRole(String role) { return roles.contains(role); }
}
