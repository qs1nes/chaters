package com.example.userservice.api.factories;

import com.example.userservice.api.dto.FollowerResponseDTO;
import com.example.userservice.store.entity.FollowersEntity;
import com.example.userservice.store.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class FollowerResponseFactory {

    public FollowerResponseDTO toFollowerDto(FollowersEntity followersEntity) {
        if (followersEntity == null || followersEntity.getFollower() == null)
            return null;

        UserEntity followerUser = followersEntity.getFollower();

        return FollowerResponseDTO.builder()
                .id(followerUser.getId())
                .username(followerUser.getUsername())
                .avatarUrl(followerUser.getAvatarUrl())
                .build();
    }


    public FollowersEntity toFollowerEntity(UserEntity user, UserEntity follower) {
        if (user == null || follower == null)
            return null;

        FollowersEntity entity = new FollowersEntity();
        entity.setUser(user);
        entity.setFollower(follower);
        return entity;
    }
}
