package com.emna.demo.game;

import com.emna.demo.ai.AIService;
import com.emna.demo.dto.AdminStatsDTO;
import com.emna.demo.dto.GameHistoryDTO;
import com.emna.demo.dto.LeaderboardEntryDTO;
import com.emna.demo.dto.NextRoundParamsDTO;
import com.emna.demo.dto.RoundResultDTO;
import com.emna.demo.dto.RoundStartRequest;
import com.emna.demo.dto.RoundStartResponse;
import com.emna.demo.dto.RoundSubmitRequest;
import com.emna.demo.model.GameRound;
import com.emna.demo.model.User;
import com.emna.demo.profile.ProfileRepository;
import com.emna.demo.profile.ProfileService;
import com.emna.demo.service.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class GameServiceImpl implements GameService {

    @Autowired
    private AIService aiService;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ProfileService profileService;

    @Autowired
    private ProfileRepository profileRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public RoundStartResponse startRound(String username, RoundStartRequest request) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + username));

        JsonNode patternResult = aiService.generatePattern(request.getGridSize());
        JsonNode gridNode = patternResult.get("grid");

        List<List<String>> pattern = convertGridNodeToList(gridNode);

        int exposureTime = computeExposureTime(request.getGridSize());

        GameRound round = new GameRound();
        round.setUser(user);
        round.setGridSize(request.getGridSize());
        round.setExposureTime(exposureTime);
        round.setTargetGridJson(gridNode.toString());
        round.setPlayedAt(LocalDateTime.now());

        GameRound savedRound = gameRepository.save(round);

        return new RoundStartResponse(savedRound.getId(), pattern, exposureTime);
    }

    @Override
    public RoundResultDTO submitRound(String username, RoundSubmitRequest request) {
        GameRound round = gameRepository.findById(request.getRoundId())
                .orElseThrow(() -> new RuntimeException("Round introuvable : " + request.getRoundId()));

        try {
            String targetGridJson = round.getTargetGridJson();
            String playerGridJson = objectMapper.writeValueAsString(request.getPlayerGrid());

            JsonNode scoreResult = aiService.scoreAttempt(targetGridJson, playerGridJson);

            int score = scoreResult.get("score").asInt();
            String dominantMistake = scoreResult.has("dominant_mistake")
                    ? scoreResult.get("dominant_mistake").asText() : null;
            String verdict = scoreResult.get("verdict").asText();
            JsonNode cellResultsNode = scoreResult.get("cell_results");
            List<List<String>> heatmap = convertGridNodeToList(cellResultsNode);

            round.setPlayerScore(score);
            round.setDominantMistake(dominantMistake);
            round.setAiVerdict(verdict);
            gameRepository.save(round);

            profileService.updateProfileAfterRound(username, round);

            return new RoundResultDTO(score, verdict, dominantMistake, heatmap);

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du scoring du round : " + e.getMessage(), e);
        }
    }

    @Override
    public List<GameHistoryDTO> getHistory(String username) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + username));

        return gameRepository.findByUserOrderByPlayedAtDesc(user)
                .stream()
                .map(r -> new GameHistoryDTO(
                        r.getId(),
                        r.getGridSize(),
                        r.getPlayerScore(),
                        r.getDominantMistake(),
                        r.getAiVerdict(),
                        r.getPlayedAt()
                ))
                .toList();
    }

    @Override
    public NextRoundParamsDTO getNextRoundParams(String username) {
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + username));

        List<GameRound> recentRounds = gameRepository.findByUserOrderByPlayedAtDesc(user)
                .stream()
                .limit(5)
                .toList();

        if (recentRounds.isEmpty()) {
            return new NextRoundParamsDTO("BEGINNER", "3x3", 5,
                    "Premier round : paramètres de départ standards.");
        }

        String historySummary = buildHistorySummary(recentRounds);

        try {
            JsonNode difficultyResult = aiService.recommendDifficulty(historySummary);

            String difficulty = difficultyResult.get("difficulty").asText();
            String gridSize = difficultyResult.get("grid_size").asText();
            int exposureTime = difficultyResult.get("exposure_time").asInt();
            String reasoning = difficultyResult.get("reasoning").asText();

           
            profileRepository.findByUser(user).ifPresent(profile -> {
                profile.setCurrentDifficulty(difficulty);
                profileRepository.save(profile);
            });

            return new NextRoundParamsDTO(difficulty, gridSize, exposureTime, reasoning);
        } catch (Exception e) {
            return new NextRoundParamsDTO("BEGINNER", "3x3", 5,
                    "Paramètres par défaut (analyse IA indisponible).");
        }
    }

    @Override
    public List<LeaderboardEntryDTO> getLeaderboard() {
        return profileRepository.findAll()
                .stream()
                .filter(profile -> profile.getTotalGames() > 0)
                .sorted((a, b) -> Double.compare(b.getAverageScore(), a.getAverageScore()))
                .map(profile -> new LeaderboardEntryDTO(
                        profile.getUser().getUsername(),
                        profile.getAverageScore(),
                        profile.getTotalGames()
                ))
                .toList();
    }

    @Override
    public AdminStatsDTO getAdminStats() {
        Long totalRounds = gameRepository.countAllRounds();
        Double globalAverage = gameRepository.findGlobalAverageScore();
        long totalPlayers = profileRepository.findAll()
                .stream()
                .filter(profile -> profile.getTotalGames() > 0)
                .count();

        return new AdminStatsDTO(
                totalRounds,
                globalAverage != null ? globalAverage : 0.0,
                (int) totalPlayers
        );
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

    private List<List<String>> convertGridNodeToList(JsonNode gridNode) {
        List<List<String>> result = new ArrayList<>();
        for (JsonNode row : gridNode) {
            List<String> rowList = new ArrayList<>();
            for (JsonNode cell : row) {
                rowList.add(cell.asText());
            }
            result.add(rowList);
        }
        return result;
    }

    private int computeExposureTime(String gridSize) {
        return switch (gridSize) {
            case "3x3" -> 5;
            case "4x4" -> 6;
            case "5x5" -> 8;
            default -> 5;
        };
    }
}