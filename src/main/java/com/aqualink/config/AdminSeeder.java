package com.aqualink.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JdbcTemplate jdbc;
    private final String phone;
    private final String password;
    private final String name;

    public AdminSeeder(UserRepository users, PasswordEncoder encoder, JdbcTemplate jdbc,
                       @Value("${app.admin.phone:}") String phone,
                       @Value("${app.admin.password:}") String password,
                       @Value("${app.admin.name:System Admin}") String name) {
        this.users = users;
        this.encoder = encoder;
        this.jdbc = jdbc;
        this.phone = phone;
        this.password = password;
        this.name = name;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (phone.isBlank() || password.isBlank()) {
            System.out.println("AdminSeeder: ADMIN_PHONE / ADMIN_PASSWORD not set, skipping.");
            return;
        }

        User admin = users.findByPhoneE164(phone).orElseGet(() ->
            users.save(new User(UUID.randomUUID().toString(), phone, encoder.encode(password), name)));

        Long roleId = findRoleId();
        if (roleId == null) {
            // Adjust if your roles table has other required columns
            jdbc.update("INSERT INTO roles (code) VALUES ('ADMIN')");
            roleId = findRoleId();
        }

        Integer linked = jdbc.queryForObject(
            "SELECT COUNT(*) FROM user_roles WHERE user_id = ? AND role_id = ?",
            Integer.class, admin.getId(), roleId);

        if (linked == null || linked == 0) {
            // community_id left NULL = platform-wide admin
            jdbc.update("INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)", admin.getId(), roleId);
        }
        System.out.println("AdminSeeder: admin ready for " + phone);
    }

    private Long findRoleId() {
        return jdbc.query("SELECT id FROM roles WHERE code = 'ADMIN'",
            rs -> rs.next() ? rs.getLong(1) : null);
    }
}