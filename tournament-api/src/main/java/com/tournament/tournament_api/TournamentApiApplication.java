package com.tournament.tournament_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.tournament")
@EntityScan(basePackages = "com.tournament.entity")
@EnableJpaRepositories(basePackages = "com.tournament.repository")
public class TournamentApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TournamentApiApplication.class, args);
    }
}