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
    void getFollowers_testForCheckingFollowers_success() {
      Long id = 1L;
      UserEntity user = new UserEntity();
      user.setId(id);

      FollowersEntity follower1 = new FollowersEntity();
      FollowersEntity follower2 = new FollowersEntity();

      when(userRepository.findById(id)).thenReturn(Optional.of(user));
      when(followersRepository.findByUser(user)).thenReturn(List.of(follower1, follower2));
      FollowerResponseDTO dto = mock(FollowerResponseDTO.class);
      when(followerResponseFactory.toFollowerDto(any(FollowersEntity.class)))
              .thenReturn(dto);

      var result = followersService.getAllFollowers(id);

      assertEquals(2, result.size());
      verify(followersRepository, times(1)).findByUser(user);
      verify(followerResponseFactory, times(2)).toFollowerDto(any(FollowersEntity.class));
    }

    @Test
    void getFollowers_userNotFound() {
        Long id = 1L;

        when(userRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () ->
                followersService.getAllFollowers(id));

        verify(followersRepository, times(0)).findById(id);

    }

    @Test
    void getFollowers_NullOrNegative() {
        assertThrows(IllegalArgumentException.class, () -> followersService.getAllFollowers(null));
        assertThrows(IllegalArgumentException.class, () -> followersService.getAllFollowers(-1L));

        verify(followersRepository, times(0)).findByUser(null);
    }

    @Test
    void existsByUserAndFollower_testForCheckingExists_success() {
        Long userId = 1L;
        UserEntity user = new UserEntity();
        user.setId(userId);

        Long followerId = 2L;
        UserEntity follower = new UserEntity();
        follower.setId(followerId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(follower));

        when(followersRepository.existsByUserAndFollower(user, follower)).thenReturn(true);

        boolean result = followersService.existsByUserAndFollower(followerId, userId);

        assertTrue(result);
        verify(followersRepository).existsByUserAndFollower(user, follower);
    }

    @Test
    void existsByUserAndFollower_userNotFound() {
        Long userId = 1L;
        Long followerId = 2L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                followersService.existsByUserAndFollower(followerId, userId));

        verify(followersRepository, never()).existsByUserAndFollower(any(), any());
    }

    @Test
    void existsByUserAndFollower_followerNotFound() {
        Long userId = 1L;

        Long followerId = 2L;

        when(userRepository.findById(userId)).thenReturn(Optional.of(new  UserEntity()));
        when(userRepository.findById(followerId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                followersService.existsByUserAndFollower(followerId, userId));

        verify(followersRepository, never()).existsByUserAndFollower(any(), any());
    }

    @Test
    void existsByUserAndFollower_relationNotExists() {
        Long userId = 1L;
        UserEntity user = new UserEntity();
        user.setId(userId);

        Long followerId = 2L;
        UserEntity follower = new UserEntity();
        follower.setId(followerId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(follower));
        when(followersRepository.existsByUserAndFollower(user, follower)).thenReturn(false);

        boolean result = followersService.existsByUserAndFollower(followerId, userId);

        assertFalse(result);
        verify(followersRepository).existsByUserAndFollower(user, follower);
    }


    @Test
    void existsByUserAndFollower_NullOrNegative() {
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(null, null));
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(-1L, null));
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(2L, null));
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(2L, -1L));
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(null, 2L));
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(-2L, 2L));

        verify(followersRepository, times(0)).existsByUserAndFollower(any(), any());
    }

    @Test
    void getFollowing_ReturnsFollowingList_success() {
        Long userId = 1L;
        UserEntity user = new UserEntity();
        user.setId(userId);

        Long followerId = 2L;
        FollowersEntity follower = new FollowersEntity();
        follower.setId(followerId);

        Long followerId1 = 3L;
        FollowersEntity follower1 = new FollowersEntity();
        follower.setId(followerId1);

        FollowerResponseDTO dto = mock(FollowerResponseDTO.class);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(followersRepository.findByFollower(user)).thenReturn(List.of(follower, follower1));
        when(followerResponseFactory.toFollowerDto(follower)).thenReturn(dto);
        when(followerResponseFactory.toFollowerDto(follower1)).thenReturn(dto);

        List<FollowerResponseDTO> followers = followersService.getFollowing(userId);

        assertNotNull(followers);
        assertEquals(2, followers.size());
        assertTrue(followers.contains(dto));

        verify(userRepository).findById(userId);
        verify(followersRepository).findByFollower(user);
        verify(followerResponseFactory).toFollowerDto(follower);
        verify(followerResponseFactory).toFollowerDto(follower1);
    }

    @Test
    void getFollowing_ReturnsFollowingList_UserNotFound() {
        Long userId = 1L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () ->
                followersService.getFollowing(userId));

        verify(userRepository).findById(userId);
    }

    @Test
    void getFollowing_ReturnsFollowingList_NullOrNegative() {
        assertThrows(IllegalArgumentException.class, () -> followersService.getFollowing(null));
        assertThrows(IllegalArgumentException.class, () -> followersService.getFollowing(-1L));

        verify(followersRepository, times(0)).findByFollower(any());
    }


    @Test
    void follow_FunctionForFollow_success() {
        Long userId = 1L;
        UserEntity user = new UserEntity();
        user.setId(userId);

        Long followerId = 2L;
        UserEntity follower = new UserEntity();
        follower.setId(followerId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(follower));
        when(followersRepository.save(any(FollowersEntity.class))).thenReturn(new FollowersEntity());
        FollowerResponseDTO dto = mock(FollowerResponseDTO.class);
        when(followerResponseFactory.toFollowerDto(any(FollowersEntity.class)))
                .thenReturn(dto);

        var result = followersService.follow(followerId, userId);
        assertNotNull(result);

        verify(userRepository).findById(userId);
        verify(userRepository).findById(followerId);
        verify(followersRepository).save(any(FollowersEntity.class));
    }

    @Test
    void follow_FunctionForFollow_UserNotFound() {
        Long userId = 1L;
        Long followerId = 2L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                followersService.follow(followerId, userId));

        verify(userRepository).findById(userId);
        verify(userRepository, never()).findById(followerId);
    }

    @Test
    void follow_FunctionForFollow_FollowerNotFound() {
        Long userId = 2L;
        Long followerId = 1L;

        when(userRepository.findById(userId)).thenReturn(Optional.of(new UserEntity()));
        when(userRepository.findById(followerId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                followersService.follow(followerId, userId));

        verify(userRepository).findById(userId);
        verify(userRepository).findById(followerId);
    }


    @Test
    void follow_FunctionForFollow_NullOrNegative() {
        assertThrows(IllegalArgumentException.class, () -> followersService.follow(null, -1L));
        assertThrows(IllegalArgumentException.class, () -> followersService.follow(1L, -1L));
        assertThrows(IllegalArgumentException.class, () -> followersService.follow(1L, null));
        assertThrows(IllegalArgumentException.class, () -> followersService.follow(1L, 1L));

        verify(followersRepository, times(0)).findByFollower(any());
    }



    @Test
    void unfollow_FunctionForUnfollow_success() {
        Long userId = 1L;
        UserEntity user = new UserEntity();
        user.setId(userId);

        Long followerId = 2L;
        UserEntity follower = new UserEntity();
        follower.setId(followerId);

        FollowersEntity relation = new FollowersEntity();
        relation.setId(10L);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(follower));

        when(followersRepository.findByUserAndFollower(user, follower)).thenReturn(Optional.of(relation));

        followersService.unfollow(followerId, userId);

        verify(followersRepository).delete(relation);
    }

    @Test
    void unfollow_FunctionForUnfollow_UserNotFound() {
        Long userId = 1L;
        Long followerId = 2L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                followersService.unfollow(followerId, userId));

        verify(userRepository).findById(userId);
        verify(userRepository, never()).findById(followerId);
    }

    @Test
    void unfollow_FunctionForUnfollow_FollowerNotFound() {
        Long userId = 1L;
        Long followerId = 2L;

        when(userRepository.findById(userId)).thenReturn(Optional.of(new UserEntity()));
        when(userRepository.findById(followerId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                followersService.unfollow(followerId, userId));

        verify(userRepository).findById(userId);

    }

    @Test
    void unfollow_FunctionForUnfollow_NullOrNegative() {
        assertThrows(IllegalArgumentException.class, () -> followersService.unfollow(null, 1L));
        assertThrows(IllegalArgumentException.class, () -> followersService.unfollow(1L, -1L));

        verify(followersRepository, times(0)).findByFollower(any());
    }


}
