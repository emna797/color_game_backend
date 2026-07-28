package com.emna.demo.profile;

import com.emna.demo.model.CoachingHistory;
import com.emna.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoachingHistoryRepository extends JpaRepository<CoachingHistory, Long> {

    List<CoachingHistory> findByUserOrderByCreatedAtDesc(User user);
}