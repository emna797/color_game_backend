package com.emna.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.emna.demo.dto.HistoryRequest;
import com.emna.demo.model.GridHistory;
import com.emna.demo.model.User;
import com.emna.demo.repository.GridHistoryRepository;

@Service
public class HistoryServiceImpl implements HistoryService {

    @Autowired
    private GridHistoryRepository historyRepository;

    @Autowired
    private UserService userService;

    @Override
    public GridHistory saveHistoryForUser(String username, HistoryRequest request) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + username));

        GridHistory history = new GridHistory();
        history.setUser(user);
        history.setRowIndex(request.getRowIndex());
        history.setColIndex(request.getColIndex());
        history.setColor(request.getColor());
        history.setChangedAt(LocalDateTime.now());

        return historyRepository.save(history);
    }

    @Override
    public void deleteHistory(GridHistory history) {
        historyRepository.delete(history);
    }

    @Override
    public void deleteHistoryById(Long id) {
        historyRepository.deleteById(id);
    }

    @Override
    public GridHistory getHistory(Long id) {
        return historyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Historique introuvable, id : " + id));
    }

    @Override
    public List<GridHistory> getAllHistory() {
        return historyRepository.findAll();
    }

    @Override
    public List<GridHistory> getHistoryByUsername(String username) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + username));
        return historyRepository.findByUser(user);
    }
}