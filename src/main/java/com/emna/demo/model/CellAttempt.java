package com.emna.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cell_attempts")
public class CellAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "round_id")
    private GameRound round;

    @Column(name = "cell_row", nullable = false)
    private Integer cellRow;

    @Column(name = "cell_col", nullable = false)
    private Integer cellCol;

    @Column(name = "target_color", nullable = false, length = 50)
    private String targetColor;

    @Column(name = "player_color", nullable = false, length = 50)
    private String playerColor;

    @Column(name = "is_exact_match", nullable = false)
    private Boolean isExactMatch;

    @Column(name = "is_family_match", nullable = false)
    private Boolean isFamilyMatch;
}