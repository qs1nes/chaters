package com.example.userservice.store.repository;

import com.example.userservice.store.entity.FollowersEntity;
import com.example.userservice.store.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowersRepository extends JpaRepository<FollowersEntity, Long> {

    List<FollowersEntity> findByUser(UserEntity user);

    List<FollowersEntity> findByFollower(UserEntity follower);

    boolean existsByUserAndFollower(UserEntity user, UserEntity follower);

    void deleteByUserAndFollower(UserEntity user, UserEntity follower);

    Optional<FollowersEntity> findByUserAndFollower(UserEntity user, UserEntity follower);
}

