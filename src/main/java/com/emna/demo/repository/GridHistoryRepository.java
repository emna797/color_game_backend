package com.emna.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.emna.demo.model.GridHistory;
import com.emna.demo.model.User;

@Repository
public interface GridHistoryRepository extends JpaRepository<GridHistory, Long> {

    List<GridHistory> findByUser(User user);

    List<GridHistory> findByUserId(Long userId);
}