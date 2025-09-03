package com.example.userservice.controller;

import com.example.userservice.api.dto.FollowerResponseDTO;
import com.example.userservice.service.FollowersService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/users/{userId}/followers")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FollowerController {
    FollowersService followersService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping
    public List<FollowerResponseDTO> getAllFollowers(@PathVariable Long userId) {
        log.debug("getAllFollowers({})", userId);
        return followersService.getAllFollowers(userId);

    }
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/exists/{followerId}")
    public boolean existsByUserAndFollower(@PathVariable Long userId, @PathVariable Long followerId) {
        log.debug("existsByUserAndFollower({}, {})", userId, followerId);
        return followersService.existsByUserAndFollower(userId, followerId);
    }
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/following")
    public List<FollowerResponseDTO> getFollowing(@PathVariable Long userId) {
        log.debug("getFollowing({})", userId);
        return followersService.getFollowing(userId);
    }
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/{followerId}")
    public FollowerResponseDTO follow(@PathVariable Long userId, @PathVariable Long followerId) {
        log.debug("follow({}, {})", userId, followerId);
        return followersService.follow(followerId, userId);
    }
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/{followerId}")
    public void unfollow(@PathVariable Long userId, @PathVariable Long followerId) {
        log.debug("unfollow({}, {})", userId, followerId);
        followersService.unfollow(followerId, userId);
    }
}

