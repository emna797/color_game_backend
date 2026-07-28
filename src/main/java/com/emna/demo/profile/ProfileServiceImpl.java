package com.emna.demo.profile;

import com.emna.demo.ai.AIService;
import com.emna.demo.dto.CoachingDTO;
import com.emna.demo.dto.CoachingHistoryItemDTO;
import com.emna.demo.dto.ProfileDTO;
import com.emna.demo.model.CoachingHistory;
import com.emna.demo.model.GameRound;
import com.emna.demo.model.PlayerProfile;
import com.emna.demo.model.User;
import com.emna.demo.service.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ProfileServiceImpl implements ProfileService {

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private CoachingHistoryRepository coachingHistoryRepository;

    @Autowired
    private com.emna.demo.game.GameRepository gameRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private AIService aiService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public ProfileDTO getProfile(String username) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + username));

        PlayerProfile profile = profileRepository.findByUser(user)
                .orElseGet(() -> createNewProfile(user));

        return new ProfileDTO(
                profile.getTotalGames(),
                profile.getAverageScore(),
                parseJsonList(profile.getKnownWeaknesses()),
                parseJsonList(profile.getKnownStrengths()),
                profile.getCurrentDifficulty()
        );
    }

    @Override
    public void updateProfileAfterRound(String username, GameRound round) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + username));

        PlayerProfile profile = profileRepository.findByUser(user)
                .orElseGet(() -> createNewProfile(user));

        // Recalculer les statistiques
        int newTotalGames = profile.getTotalGames() + 1;
        double newAverage = ((profile.getAverageScore() * profile.getTotalGames()) + round.getPlayerScore())
                / newTotalGames;

        profile.setTotalGames(newTotalGames);
        profile.setAverageScore(newAverage);
        profile.setUpdatedAt(LocalDateTime.now());

        // Ajouter la faiblesse détectée si elle n'est pas déjà connue
        if (round.getDominantMistake() != null) {
            List<String> weaknesses = parseJsonList(profile.getKnownWeaknesses());
            if (!weaknesses.contains(round.getDominantMistake())) {
                weaknesses.add(round.getDominantMistake());
                profile.setKnownWeaknesses(toJsonString(weaknesses));
            }
        }

        profileRepository.save(profile);

        // Déclencher un coaching automatique tous les 3 rounds
        if (newTotalGames % 3 == 0) {
            triggerCoaching(username);
        }
    }

    @Override
    public CoachingDTO getLatestCoaching(String username) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + username));

        List<CoachingHistory> history = coachingHistoryRepository.findByUserOrderByCreatedAtDesc(user);

        if (history.isEmpty()) {
            return new CoachingDTO("Pas encore de coaching disponible",
                    List.of("Jouez quelques rounds pour recevoir vos premiers conseils."),
                    List.of(), "Continuez à jouer !");
        }

        return parseCoachingContent(history.get(0).getContent());
    }

    @Override
    public CoachingDTO triggerCoaching(String username) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + username));

        List<GameRound> recentRounds = gameRepository.findByUserOrderByPlayedAtDesc(user)
                .stream()
                .limit(5)
                .toList();

        if (recentRounds.isEmpty()) {
            return new CoachingDTO("Pas encore assez de données",
                    List.of("Jouez quelques rounds pour recevoir votre premier coaching."),
                    List.of(), "Lancez votre premier round !");
        }

        String historySummary = buildHistorySummary(recentRounds);
        JsonNode coachingResult = aiService.generateCoaching(historySummary);

        String headline = coachingResult.get("headline").asText();
        List<String> observations = jsonArrayToList(coachingResult.get("observations"));
        List<String> drills = jsonArrayToList(coachingResult.get("drills"));
        String encouragement = coachingResult.get("encouragement").asText();

        // Sauvegarder dans l'historique de coaching
        CoachingHistory coachingHistory = new CoachingHistory();
        coachingHistory.setUser(user);
        coachingHistory.setHeadline(headline);
        coachingHistory.setContent(coachingResult.toString());
        coachingHistory.setCreatedAt(LocalDateTime.now());
        coachingHistoryRepository.save(coachingHistory);

        // Mettre à jour la date du dernier coaching sur le profil
        PlayerProfile profile = profileRepository.findByUser(user)
                .orElseGet(() -> createNewProfile(user));
        profile.setLastCoachedAt(LocalDateTime.now());
        profileRepository.save(profile);

        return new CoachingDTO(headline, observations, drills, encouragement);
    }

    private PlayerProfile createNewProfile(User user) {
        PlayerProfile profile = new PlayerProfile();
        profile.setUser(user);
        profile.setTotalGames(0);
        profile.setAverageScore(0.0);
        profile.setCurrentDifficulty("BEGINNER");
        profile.setUpdatedAt(LocalDateTime.now());
        return profileRepository.save(profile);
    }

    private String buildHistorySummary(List<GameRound> rounds) {
        StringBuilder summary = new StringBuilder();
        int i = 1;
        for (GameRound round : rounds) {
            summary.append(i++)
                    .append(". Score: ").append(round.getPlayerScore())
                    .append(", erreur dominante: ").append(round.getDominantMistake())
                    .append("\n");
        }
        return summary.toString();
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            JsonNode node = objectMapper.readTree(json);
            List<String> result = new ArrayList<>();
            node.forEach(item -> result.add(item.asText()));
            return result;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private String toJsonString(List<String> list) {
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<String> jsonArrayToList(JsonNode arrayNode) {
        if (arrayNode == null) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        arrayNode.forEach(item -> result.add(item.asText()));
        return result;
    }

    private CoachingDTO parseCoachingContent(String contentJson) {
        try {
            JsonNode node = objectMapper.readTree(contentJson);
            return new CoachingDTO(
                    node.get("headline").asText(),
                    jsonArrayToList(node.get("observations")),
                    jsonArrayToList(node.get("drills")),
                    node.get("encouragement").asText()
            );
        } catch (Exception e) {
            return new CoachingDTO("Erreur de lecture du coaching", List.of(), List.of(), "");
        }
    }
    @Override
    public List<CoachingHistoryItemDTO> getCoachingHistory(String username) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + username));

        List<CoachingHistory> history = coachingHistoryRepository.findByUserOrderByCreatedAtDesc(user);

        return history.stream()
                .map(this::toHistoryItemDTO)
                .toList();
    }

    private CoachingHistoryItemDTO toHistoryItemDTO(CoachingHistory entry) {
        CoachingDTO parsed = parseCoachingContent(entry.getContent());
        return new CoachingHistoryItemDTO(
                parsed.getHeadline(),
                parsed.getObservations(),
                parsed.getDrills(),
                parsed.getEncouragement(),
                entry.getCreatedAt()
        );
    }
}