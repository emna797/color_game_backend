package com.emna.demo.game;

import com.emna.demo.model.GameRound;
import com.emna.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GameRepository extends JpaRepository<GameRound, Long> {

    List<GameRound> findByUser(User user);

    List<GameRound> findByUserOrderByPlayedAtDesc(User user);

    @Query("SELECT AVG(r.playerScore) FROM GameRound r WHERE r.playerScore IS NOT NULL")
    Double findGlobalAverageScore();

    @Query("SELECT COUNT(r) FROM GameRound r")
    Long countAllRounds();
}