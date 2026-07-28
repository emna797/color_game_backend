package com.emna.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NextRoundParamsDTO {
    private String difficulty;
    private String gridSize;
    private Integer exposureTime;
    private String reasoning;
}