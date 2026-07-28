package com.emna.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoundStartResponse {
    private Long roundId;
    private List<List<String>> pattern;
    private Integer exposureTime;
}