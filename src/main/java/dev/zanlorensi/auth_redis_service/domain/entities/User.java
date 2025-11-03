package dev.zanlorensi.auth_redis_service.domain.entities;

import dev.zanlorensi.auth_redis_service.domain.enums.Role;
import dev.zanlorensi.auth_redis_service.domain.enums.UserStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.br.CPF;

import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;
    @NotNull
    @NotBlank
    private String password;

    @Column(unique = true)
    @Email
    @NotNull
    @NotBlank
    private String email;

    @Enumerated(EnumType.STRING)
    private Role role;

    @CPF
    @NotNull
    @NotBlank
    @Column(unique = true)
    private String cpf;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @Column(name = "realm" )
    private String realm;

    @Transient
    private boolean isFake = false;

}
