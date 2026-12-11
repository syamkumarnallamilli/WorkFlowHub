package com.workflowhub.backend.user.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_users_email",
                        columnNames = "email"
                ),
                @UniqueConstraint(
                        name = "uk_users_username",
                        columnNames = "username"
                )
        }
)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * Private authentication identifier.
     *
     * Example:
     * syam@gmail.com
     */
    @Column(
            nullable = false,
            length = 255
    )
    private String email;

    /*
     * Public unique identifier.
     *
     * Example:
     * syam
     *
     * Frontend can display:
     *
     * @syam
     *
     * This is NOT the password and is NOT used
     * as a security credential.
     */
    @Column(
            nullable = false,
            length = 50
    )
    private String username;

    @Column(
            name = "password_hash",
            nullable = false,
            length = 255
    )
    private String passwordHash;

    @Column(
            name = "first_name",
            nullable = false,
            length = 100
    )
    private String firstName;

    /*
     * Last name is optional.
     */
    @Column(
            name = "last_name",
            length = 100
    )
    private String lastName;

    @Column(
            name = "email_verified",
            nullable = false
    )
    private boolean emailVerified = false;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 30
    )
    private UserStatus status = UserStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "platform_role",
            nullable = false,
            length = 30
    )
    private PlatformRole platformRole = PlatformRole.USER;

    /**
     * Required by JPA.
     */
    protected User() {
    }

    /**
     * Creates a new user account.
     */
    public User(
            String email,
            String username,
            String passwordHash,
            String firstName,
            String lastName
    ) {
        this.email = email;
        this.username = username;
        this.passwordHash = passwordHash;
        this.firstName = firstName;
        this.lastName = lastName;
        this.emailVerified = false;
        this.status = UserStatus.ACTIVE;
        this.platformRole = PlatformRole.USER;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public UserStatus getStatus() {
        return status;
    }

    public PlatformRole getPlatformRole() {
        return platformRole;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    public void setPlatformRole(PlatformRole platformRole) {
        this.platformRole = platformRole;
    }
}