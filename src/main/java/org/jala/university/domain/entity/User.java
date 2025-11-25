package org.jala.university.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jala.university.commons.domain.entity.BaseEntity;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Entidad User para el módulo credit-card-module.
 * <p>
 * Esta clase se mantiene sincronizada con la entidad homónima en
 * account-module para evitar incompatibilidades en tiempo de ejecución.
 */
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public final class User implements BaseEntity<UUID> {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column
    private String email;

    @Column
    private String phone;

    /**
     * Nombre propio del usuario (nullable para retrocompatibilidad).
     */
    @Column(name = "first_name", nullable = true)
    private String firstName;

    /**
     * Apellido del usuario (nullable para retrocompatibilidad).
     */
    @Column(name = "last_name", nullable = true)
    private String lastName;

    @Enumerated(EnumType.ORDINAL)
    private Role role;

    @OneToMany
    @JoinColumn(name = "user_id")
    @Builder.Default
    private List<Account> accounts = new ArrayList<>();

    @CreatedDate
    private Date created;

    @LastModifiedDate
    private Date updated;

    @Override
    public UUID getId() {
        return id;
    }
}
