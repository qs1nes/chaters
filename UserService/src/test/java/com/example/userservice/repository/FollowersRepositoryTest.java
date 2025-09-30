package com.example.userservice.repository;

import com.example.userservice.store.entity.FollowersEntity;
import com.example.userservice.store.entity.UserEntity;
import com.example.userservice.store.repository.FollowersRepository;
import com.example.userservice.store.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class FollowersRepositoryTest {

    @Autowired
    private FollowersRepository followersRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("findByUser returns the username if it exists")
    void findByUser_ShouldReturnUser() {
        UserEntity user = new UserEntity();
        user.setUsername("username");
        user.setEmail("user@example.com");
        user.setPasswordHash("password");
        userRepository.save(user);

        UserEntity follower = new UserEntity();
        follower.setUsername("follower");
        follower.setEmail("follower@example.com");
        follower.setPasswordHash("password");
        userRepository.save(follower);

        FollowersEntity followersEntity = new FollowersEntity();
        followersEntity.setUser(user);
        followersEntity.setFollower(follower);
        followersRepository.save(followersEntity);

        List<FollowersEntity> result = followersRepository.findByUser(user);

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("username", result.get(0).getUser().getUsername());
        Assertions.assertEquals("follower", result.get(0).getFollower().getUsername());
    }

    @Test
    @DisplayName("findByFollower returns the follower if it exists")
    void findByFollower_ShouldReturnFollower() {
        UserEntity user = new UserEntity();
        user.setUsername("username");
        user.setEmail("user@example.com");
        user.setPasswordHash("password");
        userRepository.save(user);

        UserEntity follower = new UserEntity();
        follower.setUsername("follower");
        follower.setEmail("follower@example.com");
        follower.setPasswordHash("password");
        userRepository.save(follower);

        FollowersEntity followersEntity = new FollowersEntity();
        followersEntity.setUser(user);
        followersEntity.setFollower(follower);
        followersRepository.save(followersEntity);

        List<FollowersEntity> result = followersRepository.findByFollower(follower);

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("follower", result.get(0).getFollower().getUsername());
        Assertions.assertEquals("username", result.get(0).getUser().getUsername());
    }

    @Test
    @DisplayName("existsByUserAndFollower returns the true if it exists")
    void existsByUserAndFollower_ShouldReturnTrue() {
        UserEntity user = new UserEntity();
        user.setUsername("username");
        user.setEmail("user@example.com");
        user.setPasswordHash("password");
        userRepository.save(user);

        UserEntity follower = new UserEntity();
        follower.setUsername("follower");
        follower.setEmail("follower@example.com");
        follower.setPasswordHash("password");
        userRepository.save(follower);

        FollowersEntity followersEntity = new FollowersEntity();
        followersEntity.setUser(user);
        followersEntity.setFollower(follower);
        followersRepository.save(followersEntity);

        boolean result = followersRepository.existsByUserAndFollower(user, follower);

        Assertions.assertTrue(result);
    }

    @Test
    @DisplayName("findByUserAndFollower returns the relation between user and follower if it exists")
    void findByUserAndFollower_ShouldReturnRelationBetweenUserAndFollower() {
        UserEntity user = new UserEntity();
        user.setUsername("username");
        user.setEmail("user@example.com");
        user.setPasswordHash("password");
        userRepository.save(user);

        UserEntity follower = new UserEntity();
        follower.setUsername("follower");
        follower.setEmail("follower@example.com");
        follower.setPasswordHash("password");
        userRepository.save(follower);

        FollowersEntity followersEntity = new FollowersEntity();
        followersEntity.setUser(user);
        followersEntity.setFollower(follower);
        followersRepository.save(followersEntity);

        Optional<FollowersEntity> result = followersRepository.findByUserAndFollower(user, follower);
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals("follower", result.get().getFollower().getUsername());
        Assertions.assertEquals("username", result.get().getUser().getUsername());

    }


}
