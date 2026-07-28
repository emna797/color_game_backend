package com.emna.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "player_profiles")
public class PlayerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(name = "total_games")
    private Integer totalGames = 0;

    @Column(name = "average_score")
    private Double averageScore = 0.0;

    @Lob
    @Column(name = "known_weaknesses", columnDefinition = "TEXT")
    private String knownWeaknesses;

    @Lob
    @Column(name = "known_strengths", columnDefinition = "TEXT")
    private String knownStrengths;

    @Column(name = "current_difficulty", length = 50)
    private String currentDifficulty = "BEGINNER";

    @Column(name = "last_coached_at")
    private LocalDateTime lastCoachedAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}