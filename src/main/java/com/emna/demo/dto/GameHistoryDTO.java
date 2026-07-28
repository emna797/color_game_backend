package com.emna.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameHistoryDTO {
    private Long roundId;
    private String gridSize;
    private Integer playerScore;
    private String dominantMistake;
    private String aiVerdict;
    private LocalDateTime playedAt;
}