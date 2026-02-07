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
    public List<FollowerResponseDTO> getAllFollowers(@PathVariable("userId") Long userId) {
        log.info("getAllFollowers for({})", userId);
        return followersService.getAllFollowers(userId);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/exists/{followerId}")
    public boolean existsByUserAndFollower(@PathVariable("userId") Long userId,
                                           @PathVariable("followerId") Long followerId) {
        log.info("existsByUserAndFollower({}, {})", userId, followerId);
        return followersService.existsByUserAndFollower(userId, followerId);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/following")
    public List<FollowerResponseDTO> getFollowing(@PathVariable("userId") Long userId) {
        log.info("getFollowing({})", userId);
        return followersService.getFollowing(userId);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/{followerId}")
    public FollowerResponseDTO follow(@PathVariable("userId") Long userId,
                                      @PathVariable("followerId") Long followerId) {
        log.info("follow({}, {})", userId, followerId);
        return followersService.follow(followerId, userId);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @DeleteMapping("/{followerId}")
    public void unfollow(@PathVariable("userId") Long userId,
                         @PathVariable("followerId") Long followerId) {
        log.info("unfollow({}, {})", userId, followerId);
        followersService.unfollow(followerId, userId);
    }
}