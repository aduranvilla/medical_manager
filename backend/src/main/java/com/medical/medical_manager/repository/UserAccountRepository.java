package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
	Optional<UserAccount> findByUsername(String username);
	List<UserAccount> findAllByOrderByFullNameAsc();
	List<UserAccount> findByEnabledTrueOrderByFullNameAsc();
	long countByRole(Role role);
	long countByEnabledTrue();
	long countByEnabledFalse();
	boolean existsByUsername(String username);
	boolean existsByEmail(String email);
	boolean existsByDocumentNumber(String documentNumber);
	boolean existsByUsernameAndIdNot(String username, Long id);
	boolean existsByEmailAndIdNot(String email, Long id);
	boolean existsByDocumentNumberAndIdNot(String documentNumber, Long id);
	boolean existsByEmailAndUsernameNot(String email, String username);
	boolean existsByDocumentNumberAndUsernameNot(String documentNumber, String username);
}
