package com.example.authservice.store.entity;

import jakarta.persistence.*;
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
    @Column(nullable = false, unique = true)
    String username;
    @Column(nullable = false)
    String email;
    @Column(nullable = false)
    String password;
    @Column(nullable = false)
    private LocalDateTime date;

    @ManyToMany(fetch = FetchType.EAGER)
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
