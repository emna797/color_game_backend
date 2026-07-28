package com.emna.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoachingDTO {
    private String headline;
    private List<String> observations = new ArrayList<>();
    private List<String> drills = new ArrayList<>();
    private String encouragement;
}