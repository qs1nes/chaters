package com.example.authservice.store.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;


import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Builder
@Table(name = "auth_users")
public class AuthUserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @NotBlank
    @Column(nullable = false, unique = true)
    String username;
    @NotBlank
    @Email
    @Column(nullable = false)
    String email;
    @Column(nullable = false)
    @NotBlank
    String password;
    @Column(nullable = false)
    private LocalDateTime date;

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
          @JoinTable(
                  name = "auth_user_roles",
                  joinColumns = @JoinColumn(name = "auth_user_id"),
                  inverseJoinColumns = @JoinColumn(name = "auth_role_id")
          )
    private Set<AuthRole> roles = new HashSet<>();

    @PrePersist
    public void prePersist() {
        this.date = LocalDateTime.now();
    }
}
