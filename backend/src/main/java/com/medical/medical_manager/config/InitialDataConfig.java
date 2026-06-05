package com.medical.medical_manager.config;

import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import com.medical.medical_manager.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class InitialDataConfig {
	@Bean
	public CommandLineRunner createInitialAdmin(
		UserAccountRepository userAccountRepository,
		PasswordEncoder passwordEncoder,
		@Value("${medical-manager.initial-admin.enabled:true}") boolean enabled,
		@Value("${medical-manager.initial-admin.username:admin}") String username,
		@Value("${medical-manager.initial-admin.password:admin}") String password,
		@Value("${medical-manager.initial-admin.full-name:Administrador}") String fullName,
		@Value("${medical-manager.initial-admin.email:admin@medical-manager.local}") String email,
		@Value("${medical-manager.initial-admin.document-number:ADMIN001}") String documentNumber) {

		return args -> {
			if (!enabled) {
				return;
			}

			if (userAccountRepository.findByUsername(username).isPresent()) {
				return;
			}

			UserAccount admin = new UserAccount();
			admin.setUsername(username);
			admin.setPassword(passwordEncoder.encode(password));
			admin.setFullName(fullName);
			admin.setEmail(email);
			admin.setDocumentNumber(documentNumber);
			admin.setRole(Role.ADMIN);
			admin.setEnabled(true);

			userAccountRepository.save(admin);
		};
	}
}
