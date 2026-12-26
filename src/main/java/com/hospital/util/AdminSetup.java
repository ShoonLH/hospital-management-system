package com.hospital.util;

import com.hospital.dao.UserDAO;
import com.hospital.model.User;
import java.nio.charset.StandardCharsets;

public class AdminSetup {
    public static void main(String[] args) throws Exception {
        String username = System.getenv("HOSPITAL_ADMIN_USERNAME");
        if (username == null || username.isBlank()) username = "portfolio-admin";
        String password = System.getenv("HOSPITAL_ADMIN_PASSWORD");
        if (username.length() > 50 || password == null || password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Set a local HOSPITAL_ADMIN_PASSWORD of 12–72 bytes and a valid username.");
        UserDAO users = new UserDAO();
        if (users.findAll().stream().anyMatch(user -> user.getRole() == User.Role.ADMIN))
            throw new IllegalStateException("An administrator already exists.");
        users.createUser(username, password, "Local administrator", User.Role.ADMIN, "admin@example.com", "");
        System.out.println("Local administrator created.");
    }
}
