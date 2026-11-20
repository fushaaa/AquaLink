package com.aqualink.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, length = 36)
    private String publicId;

    @Column(name = "phone_e164", nullable = false, unique = true, length = 16)
    private String phoneE164;

    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false)
    private String status = "ACTIVE";

    public User(String publicId, String phoneE164, String passwordHash, String fullName) {
        this.publicId = publicId;
        this.phoneE164 = phoneE164;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
    }
}