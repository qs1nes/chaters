package com.example.authservice.controller_integration;


import com.example.authservice.store.entity.AuthRole;
import com.example.authservice.store.entity.AuthUserEntity;
import com.example.authservice.store.repository.AuthRoleRepository;
import com.example.authservice.store.repository.AuthUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.url=jdbc:h2:mem:admin_test_db;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
public class AdminControllerIntegrationTest {

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private MockMvc mockMvc;

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private AuthUserRepository userRepository;

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private AuthRoleRepository roleRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        roleRepository.deleteAll();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAdmin_success() throws Exception {
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem")
                .email("artem@example.com")
                .password("artem")
                .build();
        userRepository.saveAndFlush(user);

        AuthRole role = new AuthRole();
        role.setRole("ROLE_MODERATOR");
        role.setDescription("Moderator!");
        roleRepository.saveAndFlush(role);

        mockMvc.perform(
                post("/api/admin/users/" + user.getId() + "/roles")
                        .param("roleName", "ROLE_MODERATOR")
                        .with(csrf())
        )
                .andDo(print())
                .andExpect(status().isOk());

        AuthUserEntity updatedUser = userRepository.findById(user.getId()).orElseThrow();
        assertThat(updatedUser.getRoles()).anyMatch(r -> r.getRole().equals("ROLE_MODERATOR"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addRole_shouldReturnNotFound_whenUserDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/admin/users/999/roles")
                        .param("roleName", "ROLE_MODERATOR"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addRole_shouldReturnNotFound_whenRoleDoesNotExist() throws Exception {
        AuthUserEntity user = AuthUserEntity.builder()
                .username("temp_user")
                .email("temp@example.com")
                .password("password")
                .build();
        userRepository.saveAndFlush(user);

        mockMvc.perform(post("/api/admin/users/" + user.getId() + "/roles")
                        .param("roleName", "ROLE_ROMB"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addRole_shouldReturnError_WhenIdDoNotValid()throws Exception{
        AuthUserEntity user = AuthUserEntity.builder()
                .username("temp_user")
                .email("temp@example.com")
                .password("password")
                .build();
        userRepository.saveAndFlush(user);

        mockMvc.perform(
                post("/api/admin/users/" + -5 + "/roles")
                        .param("roleName", "ROLE_MODERATOR")
        )
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "USER")
    void addRole_shouldReturnForbidden_whenRoleIsUser()throws Exception{
        AuthUserEntity user = AuthUserEntity.builder()
                .username("temp_user")
                .email("temp@example.com")
                .password("password")
                .build();
        userRepository.saveAndFlush(user);

        AuthRole role = new AuthRole();
        role.setRole("ROLE_MODERATOR");
        role.setDescription("Moderator!");
        roleRepository.saveAndFlush(role);

        mockMvc.perform(
                post("/api/admin/users/" + user.getId() + "/roles")
                .param("roleName", "ROLE_MODERATOR")
        )
                .andExpect(status().isForbidden());
    }

    @Test
    void addRole_shouldForbidden_WhenUserWithoutRole()throws Exception{
        AuthUserEntity user = AuthUserEntity.builder()
                .username("temp_user")
                .email("temp@example.com")
                .password("password")
                .build();
        userRepository.saveAndFlush(user);

        AuthRole role = new AuthRole();
        role.setRole("ROLE_MODERATOR");
        role.setDescription("Moderator!");
        roleRepository.saveAndFlush(role);

        mockMvc.perform(
                post("/api/admin/users/" + user.getId() + "/roles")
                .param("roleName", "ROLE_MODERATOR")
        )
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addRole_shouldBeIdempotent_whenRoleAlreadyAssigned() throws Exception {
        AuthUserEntity user = AuthUserEntity.builder()
                .username("artem_test")
                .email("artem_idempotent@example.com")
                .password("password")
                .roles(new HashSet<>())
                .build();
        userRepository.saveAndFlush(user);

        AuthRole role = new AuthRole();
        role.setRole("ROLE_MODERATOR");
        role.setDescription("Moderator!");
        roleRepository.saveAndFlush(role);

        mockMvc.perform(post("/api/admin/users/" + user.getId() + "/roles")
                        .param("roleName", "ROLE_MODERATOR"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/admin/users/" + user.getId() + "/roles")
                        .param("roleName", "ROLE_MODERATOR"))
                .andExpect(status().isOk());


        AuthUserEntity updatedUser = userRepository.findById(user.getId()).orElseThrow();

        assertThat(updatedUser.getRoles()).hasSize(1);
        assertThat(updatedUser.getRoles())
                .extracting(AuthRole::getRole)
                .containsExactly("ROLE_MODERATOR");
    }
}
