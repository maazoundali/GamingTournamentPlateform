package com.tournament.dto.response;

import com.tournament.entity.Player;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class PlayerResponse {

    private Long   id;
    private String username;
    private String email;
    private String nickname;
    private String country;
    private String gender;       // ← new
    private Integer age;         // ← new
    private String avatarUrl;
    private Integer globalScore;
    private Integer globalRank;
    private LocalDateTime createdAt;

    public static PlayerResponse from(Player player) {
        PlayerResponse dto = new PlayerResponse();
        dto.setId(player.getId());
        dto.setUsername(player.getUsername());
        dto.setEmail(player.getEmail());
        dto.setNickname(player.getNickname());
        dto.setCountry(player.getCountry());
        dto.setGender(player.getGender());       // ← new
        dto.setAge(player.getAge());             // ← new
        dto.setAvatarUrl(player.getAvatarUrl());
        dto.setGlobalScore(player.getGlobalScore());
        dto.setGlobalRank(player.getGlobalRank());
        dto.setCreatedAt(player.getCreatedAt());
        return dto;
    }
}