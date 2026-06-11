package com.tournament.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("ADMIN")
@Getter
@Setter
@NoArgsConstructor
public class Admin extends User {

    @OneToMany(mappedBy = "admin",
               cascade = CascadeType.ALL,
               fetch = FetchType.LAZY)
    private List<Tournament> managedTournaments = new ArrayList<>();
}