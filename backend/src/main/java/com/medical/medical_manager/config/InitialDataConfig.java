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
	private static final int MIN_PASSWORD_LENGTH = 6;
	private static final int MAX_PASSWORD_LENGTH = 30;

	@Bean
	public CommandLineRunner createInitialAdmin(
		UserAccountRepository userAccountRepository,
		PasswordEncoder passwordEncoder,
		@Value("${medical-manager.initial-admin.enabled:true}") boolean enabled,
		@Value("${medical-manager.initial-admin.username:admin}") String username,
		@Value("${medical-manager.initial-admin.password:admin123}") String password,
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
			boolean passwordLengthInvalid = false;
			if (password.length() < MIN_PASSWORD_LENGTH) {
				passwordLengthInvalid = true;
			}
			if (password.length() > MAX_PASSWORD_LENGTH) {
				passwordLengthInvalid = true;
			}
			if (passwordLengthInvalid) {
				throw new IllegalStateException(
					"La contraseña inicial del administrador debe tener entre "
						+ MIN_PASSWORD_LENGTH + " y " + MAX_PASSWORD_LENGTH + " caracteres"
				);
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
