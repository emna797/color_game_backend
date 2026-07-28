package com.emna.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDTO {
    private Integer totalGames;
    private Double averageScore;
    private List<String> knownWeaknesses = new ArrayList<>();
    private List<String> knownStrengths = new ArrayList<>();
    private String currentDifficulty;
}