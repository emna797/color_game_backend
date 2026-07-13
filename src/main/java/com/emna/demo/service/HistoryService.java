package com.emna.demo.service;

import java.util.List;

import com.emna.demo.dto.HistoryRequest;
import com.emna.demo.model.GridHistory;

public interface HistoryService {

    GridHistory saveHistoryForUser(String username, HistoryRequest request);

    void deleteHistory(GridHistory history);

    void deleteHistoryById(Long id);

    GridHistory getHistory(Long id);

    List<GridHistory> getAllHistory();

    List<GridHistory> getHistoryByUsername(String username);
}