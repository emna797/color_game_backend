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
@Table(name = "game_rounds")
public class GameRound {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "grid_size", nullable = false, length = 10)
    private String gridSize;

    @Column(name = "exposure_time", nullable = false)
    private Integer exposureTime;

    @Column(name = "player_score"/*, nullable = false*/)
    private Integer playerScore;

    @Column(name = "dominant_mistake", length = 100)
    private String dominantMistake;

    @Column(name = "ai_verdict", columnDefinition = "TEXT")
    private String aiVerdict;
    
    @Lob
    @Column(name = "target_grid_json", columnDefinition = "TEXT")
    private String targetGridJson;

    @Column(name = "played_at")
    private LocalDateTime playedAt;
}