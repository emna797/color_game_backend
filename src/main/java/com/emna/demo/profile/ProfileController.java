package com.emna.demo.profile;

import com.emna.demo.dto.CoachingDTO;
import com.emna.demo.dto.ProfileDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import com.emna.demo.dto.CoachingHistoryItemDTO;
import java.util.Collections;
import java.util.List;
@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "http://localhost:4200")
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @GetMapping("/me")
    public ProfileDTO getProfile() {
        String username = getCurrentUsername();
        return profileService.getProfile(username);
    }

    @GetMapping("/coaching")
    public CoachingDTO getCoaching() {
        String username = getCurrentUsername();
        return profileService.getLatestCoaching(username);
    }

    @PostMapping("/trigger-coaching")
    public CoachingDTO triggerCoaching() {
        String username = getCurrentUsername();
        return profileService.triggerCoaching(username);
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
    @GetMapping("/coaching/history")
    public List<CoachingHistoryItemDTO> getCoachingHistory() {
        String username = getCurrentUsername();
        return profileService.getCoachingHistory(username);
    }
}