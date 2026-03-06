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
import org.springframework.boot.web.embedded.undertow.UndertowWebServer;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.FactoryBasedNavigableListAssert.assertThat;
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
    void getFollowersByFollowerId_success() {
        Long userId = 1L;
        UserEntity user= new UserEntity();
        user.setId(userId);

        FollowersEntity followers1 = new FollowersEntity();
        FollowersEntity followers2 = new FollowersEntity();
        FollowerResponseDTO dto = new FollowerResponseDTO();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(followersRepository.findByUser(user)).thenReturn(List.of(followers1, followers2));
        when(followerResponseFactory.toFollowerDto(any())).thenReturn(dto);

        List<FollowerResponseDTO> result = followersService.getAllFollowers(userId);

        assertEquals(2, result.size());
        verify(userRepository, times(1)).findById(userId);
        verify(followersRepository, times(1)).findByUser(user);
    }

    @Test
    void  getFollowersByFollowerId_notFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,() -> followersService.getAllFollowers(1L));

        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getFollowersByFollowerId_invalidId(){
        assertThrows(IllegalArgumentException.class,() -> followersService.getAllFollowers(-1L));
        assertThrows(IllegalArgumentException.class,() -> followersService.getAllFollowers(null));
    }

    @Test
    void existsByUserAndFollower_success() {
        Long userId = 1L;
        Long followerId = 2L;

        UserEntity user1 = new UserEntity();
        user1.setId(userId);
        UserEntity user2 = new UserEntity();
        user2.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user1));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(user2));
        when(followersRepository.existsByUserAndFollower(user1,user2)).thenReturn(true);

        boolean result = followersService.existsByUserAndFollower(userId,followerId);

        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, times(1)).findById(followerId);
        verify(followersRepository, times(1)).existsByUserAndFollower(user1,user2);
        assertTrue(result);
    }

    @Test
    void existsByUserAndFollower_userNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(1L, 2L));
    }

    @Test
    void existsByUserAndFollower_invalid(){
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(null, 1L));
        assertThrows(IllegalArgumentException.class, () -> followersService.existsByUserAndFollower(1L, -4L));
    }

    @Test
    void getFollowing_success(){
       Long userId = 1L;
       UserEntity user = new UserEntity();
       user.setId(userId);

       FollowersEntity f1 = new FollowersEntity();
       FollowersEntity f2 = new FollowersEntity();
       FollowerResponseDTO dto = new FollowerResponseDTO();

       when(userRepository.findById(userId)).thenReturn(Optional.of(user));
       when(followersRepository.findByFollower(user)).thenReturn(List.of(f1, f2));
       when(followerResponseFactory.toFollowerDto(any())).thenReturn(dto);

       List<FollowerResponseDTO> result = followersService.getFollowing(userId);

       assertEquals(2, result.size());
       verify(userRepository, times(1)).findById(userId);
       verify(followersRepository, times(1)).findByFollower(user);
    }

    @Test
    void getFollowing_userNotFound(){
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,() -> followersService.getFollowing(1L));
    }

    @Test
    void getFollowing_invalid(){
        assertThrows(IllegalArgumentException.class,() -> followersService.getFollowing(-1L));
        assertThrows(IllegalArgumentException.class,() -> followersService.getFollowing(null));
    }

    @Test
    void follow_success(){
        Long userId = 1L;
        UserEntity user = new UserEntity();
        user.setId(userId);
        Long followerId = 2L;
        UserEntity follower = new UserEntity();
        follower.setId(followerId);
        FollowersEntity entity = new FollowersEntity();
        FollowerResponseDTO dto = new FollowerResponseDTO();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(follower));
        when(followersRepository.findByUserAndFollower(user,follower)).thenReturn(Optional.empty());
        when(followersRepository.save(any())).thenReturn(entity);
        when(followerResponseFactory.toFollowerDto(any())).thenReturn(new FollowerResponseDTO());

        FollowerResponseDTO result = followersService.follow(userId,followerId);

        assertEquals(dto, result);
        assertNotNull(result);
    }

    @Test
    void follow_userNotFound(){
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,() -> followersService.follow(1L,2L));
    }

    @Test
    void follow_invalid(){
        assertThrows(IllegalArgumentException.class,() -> followersService.follow(1L,-1L));
        assertThrows(IllegalArgumentException.class,() -> followersService.follow(null,2L));
    }

    @Test
    void unfollow_success(){
        Long userId = 1L;
        UserEntity user = new UserEntity();
        user.setId(userId);
        Long followerId = 2L;
        UserEntity follower = new UserEntity();
        follower.setId(followerId);
        FollowersEntity entity = new FollowersEntity();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.findById(followerId)).thenReturn(Optional.of(follower));
        when(followersRepository.findByUserAndFollower(user,follower)).thenReturn(Optional.of(entity));

        followersService.unfollow(userId,followerId);

        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, times(1)).findById(followerId);
        verify(followersRepository, times(1)).findByUserAndFollower(user,follower);
        verify(followersRepository).delete(entity);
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

        assertThrows(IllegalArgumentException.class, () -> followersService.unfollow(userId, followerId));
    }
}
