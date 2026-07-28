package com.emna.demo.profile;

import java.util.List;

import com.emna.demo.dto.CoachingDTO;
import com.emna.demo.dto.CoachingHistoryItemDTO;
import com.emna.demo.dto.ProfileDTO;
import com.emna.demo.model.GameRound;

public interface ProfileService {

    ProfileDTO getProfile(String username);

    void updateProfileAfterRound(String username, GameRound round);

    CoachingDTO getLatestCoaching(String username);

    CoachingDTO triggerCoaching(String username);
    
    List<CoachingHistoryItemDTO> getCoachingHistory(String username);
    
    
}