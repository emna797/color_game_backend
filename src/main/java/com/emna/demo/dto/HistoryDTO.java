package com.emna.demo.dto;

import com.emna.demo.model.GridHistory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistoryDTO {
    private Long id;
    private String username;
    private Integer rowIndex;
    private Integer colIndex;
    private String color;
    private LocalDateTime changedAt;

    public static HistoryDTO fromEntity(GridHistory history) {
        return new HistoryDTO(
                history.getId(),
                history.getUser() != null ? history.getUser().getUsername() : null,
                history.getRowIndex(),
                history.getColIndex(),
                history.getColor(),
                history.getChangedAt()
        );
    }
}