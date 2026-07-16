package com.nexusops.identity.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_tenant_email",
                        columnNames = {
                                "tenant_id",
                                "email"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_user_tenant",
                        columnList = "tenant_id"
                ),
                @Index(
                        name = "idx_user_email",
                        columnList = "email"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "tenant_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_user_tenant"
            )
    )
    private Tenant tenant;

    @Column(
            nullable = false,
            length = 100
    )
    private String firstName;

    @Column(
            nullable = false,
            length = 100
    )
    private String lastName;

    @Column(
            nullable = false,
            length = 150
    )
    private String email;

    @Column(
            name = "password_hash",
            nullable = false,
            length = 255
    )
    private String passwordHash;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    @Builder.Default
    @Column(
            name = "email_verified",
            nullable = false
    )
    private boolean emailVerified = false;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_roles",
            joinColumns = {
                    @JoinColumn(
                            name = "user_id",
                            foreignKey = @ForeignKey(
                                    name = "fk_user_role_user"
                            )
                    )
            },
            inverseJoinColumns = {
                    @JoinColumn(
                            name = "role_id",
                            foreignKey = @ForeignKey(
                                    name = "fk_user_role_role"
                            )
                    )
            },
            uniqueConstraints = {
                    @UniqueConstraint(
                            name = "uk_user_role",
                            columnNames = {
                                    "user_id",
                                    "role_id"
                            }
                    )
            }
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    @Column(
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {

        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}