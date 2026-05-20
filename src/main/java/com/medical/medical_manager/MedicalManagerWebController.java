package com.medical.medical_manager;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MedicalManagerWebController {

	private static final String PORTAL = "/portal";
	private static final String ADMIN_USERS = "/administracion-usuarios";
	private static final String ALERTS = "/avisos";
	private static final String MEDICAL_TESTS = "/pruebas-medicas";
	private static final String APPOINTMENTS = "/citas";
	private static final String PRESCRIPTIONS = "/recetas";
	private static final String MEDICAL_REPORTS = "/informes-medicos";
	private static final String VACCINES = "/vacunas";
	private static final String MESSAGES = "/mensajeria";
	private static final String PATIENTS = "/pacientes";
	private static final String PATIENT_STATUS = "/historial";
	private static final String PROFILE = "/perfil";

	@GetMapping("/")
	public String home() {
		return "redirect:" + PORTAL;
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

	@GetMapping({PORTAL, ADMIN_USERS, ALERTS, MEDICAL_TESTS, APPOINTMENTS, PRESCRIPTIONS, MEDICAL_REPORTS, VACCINES, MESSAGES, PATIENTS, PATIENT_STATUS, PROFILE})
	public String portal() {
		return "portal";
	}
}
