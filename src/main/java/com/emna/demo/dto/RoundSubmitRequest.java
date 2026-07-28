package com.emna.demo.dto;

import lombok.Data;

import java.util.List;

@Data
public class RoundSubmitRequest {
    private Long roundId;
    private List<List<String>> playerGrid;
}