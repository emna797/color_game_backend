package com.emna.demo.profile;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.emna.demo.model.PlayerProfile;
import com.emna.demo.model.User;

@Repository
public interface ProfileRepository  extends JpaRepository<PlayerProfile,Long>{
	Optional<PlayerProfile> findByUser(User user);
}
