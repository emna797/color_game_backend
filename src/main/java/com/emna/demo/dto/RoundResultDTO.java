package com.emna.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoundResultDTO {
    private Integer playerScore;
    private String verdict;
    private String dominantMistake;
    private List<List<String>> heatmap; // "exact" / "family" / "wrong" par cellule
}