package com.example.userservice.controller;

import com.example.userservice.api.dto.FollowerResponseDTO;
import com.example.userservice.config.JwtAuthenticationFilter;
import com.example.userservice.service.FollowersService;
import com.example.userservice.store.entity.FollowersEntity;
import com.example.userservice.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = FollowerController.class)
@TestPropertySource(properties = "spring.thymeleaf.check-template-location=false")
public class FollowerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FollowersService followersService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private void mockJwtFilter() throws Exception {
        doAnswer(invocation -> {
            HttpServletRequest request = invocation.getArgument(0);
            HttpServletResponse response = invocation.getArgument(1);
            FilterChain filterChain = invocation.getArgument(2);
            filterChain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter)
                .doFilter(any(HttpServletRequest.class), any(HttpServletResponse.class), any(FilterChain.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /users/{userId}/followers -> 200 OK + body")
    void getAllFollowers_success() throws Exception {
        Long userId = 1L;
        List<FollowerResponseDTO> followers = List.of(new FollowerResponseDTO(), new FollowerResponseDTO());
        when(followersService.getAllFollowers(userId)).thenReturn(followers);

        mockJwtFilter();

        mockMvc.perform(get("/users/{userId}/followers", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /users/{userId}/followers/exists/{followerId} -> 200 OK + body")
    void existsByUserAndFollower_success() throws Exception {
        Long userId = 1L;
        Long followerId = 1L;

        when(followersService.existsByUserAndFollower(followerId,userId)).thenReturn(true);
        mockJwtFilter();

        mockMvc.perform(get("/users/{userId}/followers/exists/{followerId}", userId, followerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(true));

    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /users/{userId}/followers/following -> 200 OK + body")
    void getFollowing_success() throws Exception {
        Long userId = 1L;

        List<FollowerResponseDTO> following = List.of(new FollowerResponseDTO());
        when(followersService.getFollowing(userId)).thenReturn(following);
        mockJwtFilter();

        mockMvc.perform(get("/users/{userId}/followers/following", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("POST /users/{userId}/followers/{followerId} -> 200 OK + body")
    void follow_success() throws Exception {
        Long userId = 1L;
        Long followerId = 2L;

        when(followersService.follow(followerId,userId)).thenReturn(new FollowerResponseDTO());
        mockJwtFilter();

        mockMvc.perform(post("/users/{userId}/followers/{followerId}", userId, followerId)
                        .with(csrf()))
                .andExpect(status().isOk());

    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("DELETE /users/{userId}/followers/{followerId} -> 200 OK")
    void unfollow_success() throws Exception {
        Long userId = 1L;
        Long followerId = 2L;

        doNothing().when(followersService).unfollow(followerId, userId);
        mockJwtFilter();

        mockMvc.perform(delete("/users/{userId}/followers/{followerId}", userId, followerId)
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(followersService, times(1)).unfollow(followerId, userId);
    }

}
