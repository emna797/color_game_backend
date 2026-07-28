package com.emna.demo.game;

import com.emna.demo.dto.AdminStatsDTO;
import com.emna.demo.dto.GameHistoryDTO;
import com.emna.demo.dto.LeaderboardEntryDTO;
import com.emna.demo.dto.NextRoundParamsDTO;
import com.emna.demo.dto.RoundResultDTO;
import com.emna.demo.dto.RoundStartRequest;
import com.emna.demo.dto.RoundStartResponse;
import com.emna.demo.dto.RoundSubmitRequest;

import java.util.List;

public interface GameService {

    RoundStartResponse startRound(String username, RoundStartRequest request);

    RoundResultDTO submitRound(String username, RoundSubmitRequest request);

    List<GameHistoryDTO> getHistory(String username);

    NextRoundParamsDTO getNextRoundParams(String username);
    
    List<LeaderboardEntryDTO> getLeaderboard();

    AdminStatsDTO getAdminStats();
}