package com.emna.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class HistoryRequest {

    @JsonProperty("row_index")
    private Integer rowIndex;

    @JsonProperty("col_index")
    private Integer colIndex;

    private String color;
}