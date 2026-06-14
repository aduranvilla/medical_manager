package com.medical.medical_manager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WebController {

	@GetMapping("/")
	public String home() {
		return "redirect:/portal";
	}

	@GetMapping("/login")
	public String login(
		@RequestParam(value = "error", required = false) String error,
		@RequestParam(value = "logout", required = false) String logout,
		CsrfToken csrfToken,
		Model model
	) {
		model.addAttribute("loginError", error != null);
		model.addAttribute("logoutSuccess", logout != null);
		model.addAttribute("csrfParameterName", csrfToken.getParameterName());
		model.addAttribute("csrfToken", csrfToken.getToken());
		return "login";
	}

	@GetMapping({
		"/portal",
		"/admin",
		"/alertas",
		"/citas",
		"/recetas",
		"/resultados-medicos",
		"/vacunas",
		"/mensajes",
		"/pacientes",
		"/historial",
		"/perfil"
	})
	public String portal() {
		return "portal";
	}

	@GetMapping("/pacientes/{patientId}/historial")
	public String patientHistory(@PathVariable Long patientId) {
		return "portal";
	}
}
