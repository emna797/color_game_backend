package com.emna.demo.game;

import com.emna.demo.dto.AdminStatsDTO;
import com.emna.demo.dto.LeaderboardEntryDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/game")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminGameController {

    @Autowired
    private GameService gameService;

    @GetMapping("/leaderboard")
    public List<LeaderboardEntryDTO> getLeaderboard() {
        return gameService.getLeaderboard();
    }

    @GetMapping("/stats")
    public AdminStatsDTO getStats() {
        return gameService.getAdminStats();
    }
}