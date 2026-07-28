package com.emna.demo.dto;

import lombok.Data;

@Data
public class RoundStartRequest {
    private String gridSize; // ex: "3x3", "4x4", "5x5"
}