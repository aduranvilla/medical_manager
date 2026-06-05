package com.medical.medical_manager.security;

import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

	private final UserAccountRepository userAccountRepository;

	public DatabaseUserDetailsService(UserAccountRepository userAccountRepository) {
		this.userAccountRepository = userAccountRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Optional<UserAccount> result = userAccountRepository.findByUsername(username);
		if (result.isEmpty()) {
			throw new UsernameNotFoundException("Usuario no encontrado: " + username);
		}

		UserAccount account = result.get();

		return User.withUsername(account.getUsername())
			.password(account.getPassword())
			.roles(account.getRole().name())
			.disabled(!account.isEnabled())
			.build();
	}
}
