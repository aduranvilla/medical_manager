package com.medical.medical_manager;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MedicalManagerWebController {

	@GetMapping("/")
	public String home() {
		return "redirect:/portal";
	}

	@GetMapping("/login")
	public String login(
		@RequestParam(value = "error", required = false) String error,
		@RequestParam(value = "logout", required = false) String logout,
		Model model
	) {
		model.addAttribute("loginError", error != null);
		model.addAttribute("logoutSuccess", logout != null);
		return "login";
	}

	@GetMapping({
		"/portal",
		"/administracion-usuarios",
		"/avisos",
		"/pruebas-medicas",
		"/citas",
		"/recetas",
		"/informes-medicos",
		"/vacunas",
		"/mensajeria",
		"/pacientes",
		"/historial",
		"/perfil"
	})
	public String portal() {
		return "portal";
	}
}
