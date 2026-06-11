package com.tournament.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("PLAYER")
@Getter
@Setter
@NoArgsConstructor
public class Player extends User {

    @Column(unique = true, length = 50)
    private String nickname;

    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer globalScore = 0;

    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer globalRank = 0;

    @Column(length = 50)
    private String country;

    @Column(length = 10)
    private String gender;   // "MALE", "FEMALE", "OTHER"

    @Column
    private Integer age;

    private String avatarUrl;

    // Player's team memberships across tournaments
    @OneToMany(mappedBy = "player",
               cascade = CascadeType.ALL,
               fetch = FetchType.LAZY)
    private List<TeamMember> teamMemberships = new ArrayList<>();
}