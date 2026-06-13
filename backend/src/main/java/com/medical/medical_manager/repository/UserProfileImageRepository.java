package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.UserProfileImage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserProfileImageRepository extends JpaRepository<UserProfileImage, Long> {
	boolean existsByUserAccountUsername(String username);
	Optional<UserProfileImage> findByUserAccountUsername(String username);
	void deleteByUserAccountUsername(String username);
}
