package com.example.authservice.controller;

import com.example.authservice.service.AdminService;
import com.example.authservice.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;


import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminController.class)
@EnableMethodSecurity
public class AdminControllerTest {

    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private MockMvc mockMvc;

    @MockBean
    private AdminService adminService;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAdmin_withRoleAdmin_success() throws Exception {
        Long userId = 1L;
        String roleName = "ROLE_MODERATOR";

        doNothing().when(adminService).addRoleToUser(userId, roleName);

        mockMvc.perform(
                        post("/api/admin/users/{id}/roles", userId)
                                .param("roleName", roleName)
                                .with(csrf())
                )
                .andExpect(status().isOk())
                .andExpect(content().string("Role ROLE_MODERATOR added to user 1"));

        verify(adminService, times(1)).addRoleToUser(userId, roleName);
    }

    @Test
    void getAdmin_withoutAuth_unauthorized() throws Exception {
        mockMvc.perform(
                        post("/api/admin/users/{id}/roles", 1L)
                                .param("roleName", "ROLE_ADMIN")
                                .with(csrf())
                )
                .andExpect(status().isUnauthorized());

        verify(adminService, never()).addRoleToUser(anyLong(), anyString());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAdmin_withRoleUser_forbidden() throws Exception {
        mockMvc.perform(
                        post("/api/admin/users/{id}/roles", 1L)
                                .param("roleName", "ROLE_ADMIN")
                                .with(csrf())
                )
                .andExpect(status().isForbidden());

        verify(adminService, never()).addRoleToUser(anyLong(), anyString());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAdmin_negativeId_badRequest() throws Exception {
        Long userId = -1L;

        mockMvc.perform(
                post("/api/admin/users/{id}/roles", userId)
                        .param("roleName", "ROLE_ADMIN")
                         .with(csrf())
        )
                .andExpect(status().isBadRequest());

        verify(adminService, never()).addRoleToUser(anyLong(), anyString());
    }

}
