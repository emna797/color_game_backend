package com.emna.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.emna.demo.dto.HistoryDTO;
import com.emna.demo.dto.HistoryRequest;
import com.emna.demo.model.GridHistory;
import com.emna.demo.service.HistoryService;

@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = "http://localhost:4200")
public class HistoryController {

    @Autowired
    private HistoryService historyService;

    // Ajouter un historique 
    @PostMapping
    public HistoryDTO createHistory(@RequestBody HistoryRequest request) {
        String username = getCurrentUsername();
        GridHistory saved = historyService.saveHistoryForUser(username, request);
        return HistoryDTO.fromEntity(saved);
    }

    // Historique de l'utilisateur CONNECTÉ (page "Mon Historique")
    @GetMapping("/me")
    public List<HistoryDTO> getMyHistory() {
        String username = getCurrentUsername();
        return historyService.getHistoryByUsername(username)
                .stream()
                .map(HistoryDTO::fromEntity)
                .toList();
    }

    // Retourner tout l'historique (ADMIN)
    @GetMapping
    public List<HistoryDTO> getAllHistory() {
        return historyService.getAllHistory()
                .stream()
                .map(HistoryDTO::fromEntity)
                .toList();
    }

    // Historique filtré par utilisateur (ADMIN)
    @GetMapping("/user/{username}")
    public List<HistoryDTO> getHistoryByUsername(@PathVariable String username) {
        return historyService.getHistoryByUsername(username)
                .stream()
                .map(HistoryDTO::fromEntity)
                .toList();
    }

    // Retourner un historique par id
    @GetMapping("/{id}")
    public HistoryDTO getHistoryById(@PathVariable Long id) {
        GridHistory history = historyService.getHistory(id);
        return HistoryDTO.fromEntity(history);
    }

    // Supprimer un historique
    @DeleteMapping("/{id}")
    public void deleteHistory(@PathVariable Long id) {
        historyService.deleteHistoryById(id);
    }

    // Récupère le username stocké dans le contexte de sécurité par JwtFilter
    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}