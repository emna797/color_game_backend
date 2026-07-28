package com.emna.demo.game;

import com.emna.demo.dto.GameHistoryDTO;
import com.emna.demo.dto.NextRoundParamsDTO;
import com.emna.demo.dto.RoundResultDTO;
import com.emna.demo.dto.RoundStartRequest;
import com.emna.demo.dto.RoundStartResponse;
import com.emna.demo.dto.RoundSubmitRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:4200")
public class GameController {

    @Autowired
    private GameService gameService;

    @PostMapping("/start")
    public RoundStartResponse startRound(@RequestBody RoundStartRequest request) {
        String username = getCurrentUsername();
        return gameService.startRound(username, request);
    }

    @PostMapping("/submit")
    public RoundResultDTO submitRound(@RequestBody RoundSubmitRequest request) {
        String username = getCurrentUsername();
        return gameService.submitRound(username, request);
    }

    @GetMapping("/history")
    public List<GameHistoryDTO> getHistory() {
        String username = getCurrentUsername();
        return gameService.getHistory(username);
    }

    @GetMapping("/next-params")
    public NextRoundParamsDTO getNextRoundParams() {
        String username = getCurrentUsername();
        return gameService.getNextRoundParams(username);
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}