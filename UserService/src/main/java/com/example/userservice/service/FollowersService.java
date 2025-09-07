package com.example.userservice.service;

import com.example.userservice.api.dto.FollowerResponseDTO;
import com.example.userservice.api.factories.FollowerResponseFactory;
import com.example.userservice.store.entity.FollowersEntity;
import com.example.userservice.store.entity.UserEntity;
import com.example.userservice.store.repository.FollowersRepository;
import com.example.userservice.store.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FollowersService {
    FollowersRepository followersRepository;
    UserRepository userRepository;
    FollowerResponseFactory followerResponseFactory;


    public List<FollowerResponseDTO> getAllFollowers(Long userId) {
        log.info("Fetching all followers for user by Id={}", userId);

        if (userId == null || userId <= 0) {
            log.error("Invalid userId{} in getAllFollowers", userId);
            throw new IllegalArgumentException("User id cannot be null or empty");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with id={} in getALLFollowers", userId);
                    return new IllegalArgumentException("User not found");
                });

        List<FollowersEntity> followers = followersRepository.findByUser(user);
        log.info("Found {} followers for userId={}", followers.size(), userId);

        return followers.stream()
                .map(followerResponseFactory::toFollowerDto)
                .collect(Collectors.toList());
    }


    public boolean existsByUserAndFollower(Long followerId, Long userId) {
        log.info("Checking if followerId={} follows userId={}", followerId, userId);

        if (userId == null || userId <= 0) {
            log.error("Invalid userId{} in existsByUserAndFollower", userId);
            throw new IllegalArgumentException("User id cannot be null or empty");
        }

        if (followerId == null || followerId <= 0) {
            log.error("Invalid followerId{} in existsByUserAndFollower", followerId);
            throw new IllegalArgumentException("User id cannot be null or empty");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with id={} in existsByUserAndFollower", userId);
                    return new IllegalArgumentException("User not found");
                });

        UserEntity follower = userRepository.findById(followerId)
                .orElseThrow(() -> {
                    log.error("User not found with followerId={} in existsByUserAndFollower", followerId);
                    return new IllegalArgumentException("Follower not found");
                });


        log.debug("Exists followerId={} follows userId={}", followerId, userId);
        boolean exists = followersRepository.existsByUserAndFollower(user, follower);
        log.info("Follower relation exists? {}", exists);
        return exists;
    }

    public List<FollowerResponseDTO> getFollowing(Long userId) {
        log.info("Fetching if user have follow on userId={}", userId);

        if (userId == null || userId <= 0) {
            log.error("Invalid userId:{} in getFollowing ", userId);
            throw new IllegalArgumentException("User id cannot be null or empty");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with id:{} in getFollowing", userId);
                    return new IllegalArgumentException("User not found");
                });

        List<FollowersEntity> following = followersRepository.findByFollower(user);
        log.info("UserId={} follows on {} users", userId, following.size());

        return following.stream()
                .map(followerResponseFactory::toFollowerDto)
                .collect(Collectors.toList());
    }

    public FollowerResponseDTO follow(Long followerId, Long userId) {
        log.info("UserId={} attempts to follow userId={}", followerId, userId);

        if(userId == null || userId <= 0) {
            log.error("Invalid userId:{} in follow", userId);
            throw new IllegalArgumentException("User id cannot be null or empty");
        }

        if (followerId == null || followerId <= 0) {
            log.error("Invalid followerId{} in follow", followerId);
            throw new IllegalArgumentException("User id cannot be null or empty");
        }

        if (followerId.equals(userId)) {
            log.warn("UserId={} tried to follow themselves", userId);
            throw new IllegalArgumentException("User cannot follow themselves");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with id={} in attempts to follow user", userId);
                    return new IllegalArgumentException("User not found");
                });

        UserEntity follower = userRepository.findById(followerId)
                .orElseThrow(() -> {
                    log.error("User not found with followerId={} in attempts to follow user", followerId);
                    return new IllegalArgumentException("Follower not found");
                });

        if (followersRepository.findByUserAndFollower(user, follower).isPresent()) {
            log.warn("UserId={} is already following this user", userId);
            throw new IllegalArgumentException("Already following this user");
        }

        FollowersEntity entity = new FollowersEntity();
        entity.setUser(user);
        entity.setFollower(follower);

        FollowersEntity saved = followersRepository.save(entity);
        log.info("UserId={} successfully followed userId={}", followerId, userId);

        return followerResponseFactory.toFollowerDto(saved);
    }


    public void unfollow(Long followerId, Long userId) {
        log.info("UserId={} attempts to unfollow userId={}", followerId, userId);

        if(userId == null || userId <= 0 ) {
            log.error("Invalid userId:{} in unfollow", userId);
            throw new IllegalArgumentException("User id cannot be null or empty");
        }

        if (followerId == null || followerId <= 0) {
            log.error("Invalid followerId{} in unfollow", followerId);
            throw new IllegalArgumentException("User id cannot be null or empty");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with id={} in attempts to unfollow user", userId);
                    return new IllegalArgumentException("User not found");
                });

        UserEntity follower = userRepository.findById(followerId)
                .orElseThrow(() -> {
                    log.error("User not found with followerId={} in attempts to unfollow user", followerId);
                    return new IllegalArgumentException("Follower not found");
                });


        FollowersEntity relation = followersRepository.findByUserAndFollower(user, follower)
                .orElseThrow(() -> new IllegalArgumentException("Not following this user"));

        log.info("UserId={} successfully unfollowed userId={}", followerId, userId);
        followersRepository.delete(relation);
    }



}
