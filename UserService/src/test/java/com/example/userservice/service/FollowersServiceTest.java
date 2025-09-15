package com.example.userservice.service;

import com.example.userservice.api.dto.FollowerResponseDTO;
import com.example.userservice.api.factories.FollowerResponseFactory;
import com.example.userservice.store.entity.FollowersEntity;
import com.example.userservice.store.entity.UserEntity;
import com.example.userservice.store.repository.FollowersRepository;
import com.example.userservice.store.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FollowersServiceTest {

    @Mock
    FollowersRepository followersRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    FollowerResponseFactory followerResponseFactory;

    @InjectMocks
    FollowersService followersService;

    @Test
    void getAllFollowers_success() {
        Long userId = 1L;
        UserEntity user = new UserEntity();
        user.setId(userId);

        FollowersEntity f1 = new FollowersEntity();
        FollowersEntity f2 = new FollowersEntity();
        FollowerResponseDTO dto = mock(FollowerResponseDTO.class);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(followersRepository.findByUser(user)).thenReturn(List.of(f1, f2));
        when(followerResponseFactory.toFollowerDto(any())).thenReturn(dto);

        List<FollowerResponseDTO> result = followersService.getAllFollowers(userId);

        assertEquals(2, result.size());
        verify(followersRepository).findByUser(user);
        verify(followerResponseFactory, times(2)).toFollowerDto(any());
    }

    @Test
    void getAllFollowers_userNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> followersService.getAllFollowers(1L));
        verify(followersRepository, never()).findByUser(any());
    }

    @Test
    void getAllFollowers_invalidId() {
        assertThrows(IllegalArgumentException.class, () -> followersService.getAllFollowers(null));
        assertThrows(IllegalArgumentException.class, () -> followersService.getAllFollowers(-1L));
    }

    @Test
    void existsByUserAndFollower_success() {
        Long userId = 1L, followerId = 2L;
        UserEntity user = new UserEntity(); user.setId(userId);
        UserEntity follower = new UserEntity(); follower.setId(followerId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(follower));
        when(followersRepository.existsByUserAndFollower(user, follower)).thenReturn(true);

        boolean result = followersService.existsByUserAndFollower(followerId, userId);

        assertTrue(result);
    }

    @Test
    void existsByUserAndFollower_userOrFollowerNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(2L, 1L));

        when(userRepository.findById(1L)).thenReturn(Optional.of(new UserEntity()));
        when(userRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(2L, 1L));
    }

    @Test
    void existsByUserAndFollower_invalidId() {
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(null, 1L));
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(1L, -1L));
    }


    @Test
    void getFollowing_success() {
        Long userId = 1L;
        UserEntity user = new UserEntity();
        user.setId(userId);
        FollowersEntity f1 = new FollowersEntity();
        FollowersEntity f2 = new FollowersEntity();
        FollowerResponseDTO dto = mock(FollowerResponseDTO.class);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(followersRepository.findByFollower(user)).thenReturn(List.of(f1, f2));
        when(followerResponseFactory.toFollowerDto(any())).thenReturn(dto);

        List<FollowerResponseDTO> result = followersService.getFollowing(userId);

        assertEquals(2, result.size());
    }

    @Test
    void getFollowing_userNotFoundOrInvalid() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> followersService.getFollowing(1L));

        assertThrows(IllegalArgumentException.class, () -> followersService.getFollowing(null));
        assertThrows(IllegalArgumentException.class, () -> followersService.getFollowing(-1L));
    }

    @Test
    void follow_success() {
        Long userId = 1L, followerId = 2L;
        UserEntity user = new UserEntity(); user.setId(userId);
        UserEntity follower = new UserEntity(); follower.setId(followerId);
        FollowersEntity entity = new FollowersEntity();
        FollowerResponseDTO dto = mock(FollowerResponseDTO.class);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(follower));
        when(followersRepository.findByUserAndFollower(user, follower)).thenReturn(Optional.empty());
        when(followersRepository.save(any())).thenReturn(entity);
        when(followerResponseFactory.toFollowerDto(entity)).thenReturn(dto);

        FollowerResponseDTO result = followersService.follow(followerId, userId);

        assertNotNull(result);
    }

    @Test
    void follow_alreadyFollowingOrInvalid() {
        Long userId = 1L, followerId = 2L;
        UserEntity user = new UserEntity(); user.setId(userId);
        UserEntity follower = new UserEntity(); follower.setId(followerId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(follower));
        when(followersRepository.findByUserAndFollower(user, follower)).thenReturn(Optional.of(new FollowersEntity()));

        assertThrows(IllegalArgumentException.class, () -> followersService.follow(followerId, userId));
        assertThrows(IllegalArgumentException.class, () -> followersService.follow(1L, 1L));
        assertThrows(IllegalArgumentException.class, () -> followersService.follow(null, 1L));
        assertThrows(IllegalArgumentException.class, () -> followersService.follow(1L, -1L));
    }


    @Test
    void unfollow_success() {
        Long userId = 1L, followerId = 2L;
        UserEntity user = new UserEntity(); user.setId(userId);
        UserEntity follower = new UserEntity(); follower.setId(followerId);
        FollowersEntity relation = new FollowersEntity();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(follower));
        when(followersRepository.findByUserAndFollower(user, follower)).thenReturn(Optional.of(relation));

        followersService.unfollow(followerId, userId);
        verify(followersRepository).delete(relation);
    }

    @Test
    void unfollow_notFollowingOrInvalid() {
        assertThrows(IllegalArgumentException.class, () -> followersService.unfollow(null, 1L));
        assertThrows(IllegalArgumentException.class, () -> followersService.unfollow(1L, -1L));

        Long userId = 1L, followerId = 2L;
        UserEntity user = new UserEntity(); user.setId(userId);
        UserEntity follower = new UserEntity(); follower.setId(followerId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(follower));
        when(followersRepository.findByUserAndFollower(user, follower)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> followersService.unfollow(followerId, userId));
    }
}
