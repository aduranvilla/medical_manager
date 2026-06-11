package com.medical.medical_manager.repository;

import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

	@Query("select count(user) > 0 from UserAccount user where user.username = :username and user.id <> :userId")
	boolean existsDifferentUserWithUsername(@Param("username") String username, @Param("userId") Long userId);

	@Query("select count(user) > 0 from UserAccount user where user.email = :email and user.id <> :userId")
	boolean existsDifferentUserWithEmail(@Param("email") String email, @Param("userId") Long userId);

	@Query("select count(user) > 0 from UserAccount user where user.documentNumber = :documentNumber and user.id <> :userId")
	boolean existsDifferentUserWithDocumentNumber(@Param("documentNumber") String documentNumber, @Param("userId") Long userId);

	@Query("select count(user) > 0 from UserAccount user where user.email = :email and user.username <> :username")
	boolean existsDifferentUsernameWithEmail(@Param("email") String email, @Param("username") String username);

	@Query("select count(user) > 0 from UserAccount user where user.documentNumber = :documentNumber and user.username <> :username")
	boolean existsDifferentUsernameWithDocumentNumber(@Param("documentNumber") String documentNumber, @Param("username") String username);
}
