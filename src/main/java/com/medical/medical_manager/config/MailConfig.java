package com.medical.medical_manager.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class MailConfig {

	@Bean
	@ConditionalOnMissingBean(JavaMailSender.class)
	public JavaMailSender javaMailSender(
			@Value("${spring.mail.host:localhost}") String host,
			@Value("${spring.mail.port:25}") int port,
			@Value("${spring.mail.username:}") String username,
			@Value("${spring.mail.password:}") String password,
			@Value("${spring.mail.properties.mail.smtp.auth:false}") String smtpAuth,
			@Value("${spring.mail.properties.mail.smtp.starttls.enable:false}") String startTls
	) {
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		mailSender.setHost(host);
		mailSender.setPort(port);
		if (!username.isBlank()) {
			mailSender.setUsername(username);
		}
		if (!password.isBlank()) {
			mailSender.setPassword(password);
		}

		Properties properties = mailSender.getJavaMailProperties();
		properties.put("mail.smtp.auth", smtpAuth);
		properties.put("mail.smtp.starttls.enable", startTls);
		return mailSender;
	}
}
